package com.ruoyi.manage.service.impl;

import com.ruoyi.manage.domain.RyQuestion;
import com.ruoyi.manage.domain.RyQuiz;
import com.ruoyi.manage.domain.RyQuizRecord;
import com.ruoyi.manage.mapper.RyQuizMapper;
import com.ruoyi.manage.mapper.RyQuizRecordMapper;
import com.ruoyi.manage.service.IQuizStatisticsService;
import com.ruoyi.manage.service.IRyQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 扩展功能三：按测验统计成绩
 */
@Service
/**
 * 成绩统计Service业务层处理
 * 
 * @author 莫淼玲
 * @date 2026-12-21
 */
public class QuizStatisticsServiceImpl implements IQuizStatisticsService
{
    @Autowired
    private RyQuizMapper quizMapper;

    @Autowired
    private RyQuizRecordMapper recordMapper;

    @Autowired
    private IRyQuestionService questionService;

    @Override
    public Map<String, Object> quizStatistics(Long quizId)
    {
        RyQuiz quiz = quizMapper.selectRyQuizById(quizId);
        if (quiz == null)
        {
            throw new RuntimeException("测验不存在");
        }
        List<RyQuestion> questions = questionService.selectByQuizId(quizId);
        int fullScore = 0;
        for (RyQuestion q : questions)
        {
            fullScore += q.getScore() == null ? 0 : q.getScore();
        }
        List<RyQuizRecord> records = recordMapper.selectByQuizId(quizId);
        Map<String, Object> result = new HashMap<>();
        result.put("quizId", quizId);
        result.put("quizTitle", quiz.getQuizTitle());
        result.put("fullScore", fullScore);
        result.put("attendCount", records.size());
        if (records.isEmpty())
        {
            result.put("avgScore", 0);
            result.put("maxScore", 0);
            result.put("minScore", 0);
            result.put("passCount", 0);
            result.put("passRate", 0);
            return result;
        }
        int sum = 0;
        int max = 0;
        int min = Integer.MAX_VALUE;
        int pass = 0;
        int passLine = fullScore * 60 / 100;
        for (RyQuizRecord record : records)
        {
            int score = record.getScore() == null ? 0 : record.getScore();
            sum += score;
            max = Math.max(max, score);
            min = Math.min(min, score);
            if (score >= passLine)
            {
                pass++;
            }
        }
        result.put("avgScore", Math.round(sum * 100.0 / records.size()) / 100.0);
        result.put("maxScore", max);
        result.put("minScore", min);
        result.put("passCount", pass);
        result.put("passRate", Math.round(pass * 10000.0 / records.size()) / 100.0);
        return result;
    }
}
