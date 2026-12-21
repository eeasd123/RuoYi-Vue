package com.ruoyi.manage.service.impl;

import com.ruoyi.manage.domain.RyQuestion;
import com.ruoyi.manage.domain.RyQuestionOption;
import com.ruoyi.manage.domain.RyQuiz;
import com.ruoyi.manage.domain.RyQuizRecord;
import com.ruoyi.manage.domain.dto.QuizSubmitDto;
import com.ruoyi.manage.mapper.RyQuizMapper;
import com.ruoyi.manage.mapper.RyQuizRecordMapper;
import com.ruoyi.manage.service.IRyQuestionService;
import com.ruoyi.manage.service.IRyQuizRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 答题记录服务实现：包含在线答题与自动判分扩展功能
 */
@Service
/**
 * 答题记录Service业务层处理
 * 
 * @author 莫淼玲
 * @date 2026-12-21
 */
public class RyQuizRecordServiceImpl implements IRyQuizRecordService
{
    @Autowired
    private RyQuizRecordMapper recordMapper;

    @Autowired
    private RyQuizMapper quizMapper;

    @Autowired
    private IRyQuestionService questionService;

    @Override
    public RyQuizRecord selectRyQuizRecordById(Long recordId)
    {
        return recordMapper.selectRyQuizRecordById(recordId);
    }

    /**
     * 查询答题记录列表
     */
    @Override
    public List<RyQuizRecord> selectRyQuizRecordList(RyQuizRecord record)
    {
        return recordMapper.selectRyQuizRecordList(record);
    }

    /**
     * 新增答题记录
     */
    @Override
    public int insertRyQuizRecord(RyQuizRecord record)
    {
        return recordMapper.insertRyQuizRecord(record);
    }

    /**
     * 修改答题记录
     */
    @Override
    public int updateRyQuizRecord(RyQuizRecord record)
    {
        return recordMapper.updateRyQuizRecord(record);
    }

    /**
     * 删除答题记录
     */
    @Override
    public int deleteRyQuizRecordByIds(Long[] recordIds)
    {
        return recordMapper.deleteRyQuizRecordByIds(recordIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RyQuizRecord startAnswer(Long quizId, Long userId)
    {
        RyQuiz quiz = quizMapper.selectRyQuizById(quizId);
        if (quiz == null)
        {
            throw new RuntimeException("测验不存在");
        }
        if (!"1".equals(quiz.getStatus()))
        {
            throw new RuntimeException("该测验当前不可答题");
        }
        java.util.Date now = new java.util.Date();
        if (quiz.getStartTime() != null && now.before(quiz.getStartTime()))
        {
            throw new RuntimeException("测验还未开放");
        }
        if (quiz.getEndTime() != null && now.after(quiz.getEndTime()))
        {
            throw new RuntimeException("测验已截止");
        }
        RyQuizRecord exists = recordMapper.selectByQuizAndUser(quizId, userId);
        if (exists != null)
        {
            if ("1".equals(exists.getStatus()))
            {
                throw new RuntimeException("您已提交该测验，不能重复答题");
            }
            return exists;
        }
        RyQuizRecord record = new RyQuizRecord();
        record.setQuizId(quizId);
        record.setUserId(userId);
        record.setStatus("0");
        recordMapper.insertRyQuizRecord(record);
        return record;
    }

    /**
     * 扩展功能二：交卷自动判分。
     * 按 ry_question_option.is_answer 比对学生选择的选项；多选题需全部选对才得分。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> submitAnswer(QuizSubmitDto dto, Long userId)
    {
        RyQuizRecord record = recordMapper.selectRyQuizRecordById(dto.getRecordId());
        if (record == null)
        {
            throw new RuntimeException("答题记录不存在");
        }
        if (!userId.equals(record.getUserId()))
        {
            throw new RuntimeException("只能提交自己的答卷");
        }
        if ("1".equals(record.getStatus()))
        {
            throw new RuntimeException("该答卷已提交");
        }
        RyQuiz quiz = quizMapper.selectRyQuizById(record.getQuizId());
        if (quiz == null)
        {
            throw new RuntimeException("测验不存在");
        }
        List<RyQuestion> questions = questionService.selectByQuizId(record.getQuizId());
        Map<Long, List<String>> submitted = new HashMap<>();
        if (dto.getAnswers() != null)
        {
            for (QuizSubmitDto.AnswerItem item : dto.getAnswers())
            {
                if (item.getOptionLabels() != null)
                {
                    submitted.put(item.getQuestionId(), item.getOptionLabels());
                }
            }
        }
        int score = 0;
        int correct = 0;
        int fullScore = 0;
        for (RyQuestion q : questions)
        {
            fullScore += q.getScore() == null ? 0 : q.getScore();
            Set<String> correctLabels = q.getOptions() == null ? Collections.emptySet() : q.getOptions().stream()
                    .filter(o -> "1".equals(o.getIsAnswer()))
                    .map(RyQuestionOption::getOptionLabel)
                    .collect(Collectors.toSet());
            List<String> chosen = submitted.getOrDefault(q.getQuestionId(), Collections.emptyList());
            if (!correctLabels.isEmpty() && normalize(correctLabels).equals(normalize(chosen)))
            {
                correct++;
                score += q.getScore() == null ? 0 : q.getScore();
            }
        }
        RyQuizRecord update = new RyQuizRecord();
        update.setRecordId(record.getRecordId());
        update.setScore(score);
        update.setStatus("1");
        update.setSubmitTime(new java.util.Date());
        recordMapper.updateRyQuizRecord(update);

        Map<String, Object> result = new HashMap<>();
        result.put("recordId", record.getRecordId());
        result.put("score", score);
        result.put("fullScore", fullScore);
        result.put("correctCount", correct);
        result.put("wrongCount", questions.size() - correct);
        result.put("quizTitle", quiz.getQuizTitle());
        return result;
    }

    @Override
    public List<RyQuizRecord> selectMyRecords(Long userId)
    {
        return recordMapper.selectByUserId(userId);
    }

    @Override
    public Map<String, Object> selectRecordDetail(Long recordId, Long enforceUserId)
    {
        RyQuizRecord record = recordMapper.selectRyQuizRecordById(recordId);
        if (record == null)
        {
            throw new RuntimeException("答题记录不存在");
        }
        // enforceUserId 为空表示教师/管理员查看，不限制归属；非空则学生仅可查看自己的答卷
        if (enforceUserId != null && !enforceUserId.equals(record.getUserId()))
        {
            throw new RuntimeException("只能查看自己的答卷");
        }
        Map<String, Object> result = new HashMap<>();
        result.put("record", record);
        result.put("questions", questionService.selectByQuizId(record.getQuizId()));
        return result;
    }

    private String normalize(java.util.Collection<String> labels)
    {
        if (labels == null || labels.isEmpty())
        {
            return "";
        }
        List<String> sorted = labels.stream()
                .filter(label -> label != null && !label.trim().isEmpty())
                .map(label -> label.trim().toUpperCase())
                .sorted()
                .collect(Collectors.toList());
        return String.join("", sorted);
    }
}
