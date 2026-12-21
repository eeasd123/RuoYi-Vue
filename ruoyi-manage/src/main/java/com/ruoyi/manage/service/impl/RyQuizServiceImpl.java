package com.ruoyi.manage.service.impl;

import com.ruoyi.manage.domain.RyQuestion;
import com.ruoyi.manage.domain.RyQuestionOption;
import com.ruoyi.manage.domain.RyQuiz;
import com.ruoyi.manage.domain.dto.QuizGenerateDto;
import com.ruoyi.manage.mapper.RyQuestionMapper;
import com.ruoyi.manage.mapper.RyQuestionOptionMapper;
import com.ruoyi.manage.mapper.RyQuizMapper;
import com.ruoyi.manage.service.IRyQuizService;
import com.ruoyi.manage.service.IRyQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 测验服务实现：包含随机抽题组卷扩展功能
 */
@Service
/**
 * 测验Service业务层处理
 * 
 * @author 莫淼玲
 * @date 2026-12-21
 */
public class RyQuizServiceImpl implements IRyQuizService
{
    @Autowired
    private RyQuizMapper quizMapper;

    @Autowired
    private IRyQuestionService questionService;

    @Autowired
    private RyQuestionMapper questionMapper;

    @Autowired
    private RyQuestionOptionMapper optionMapper;

    @Override
    public RyQuiz selectRyQuizById(Long quizId)
    {
        return quizMapper.selectRyQuizById(quizId);
    }

    /**
     * 查询测验列表
     */
    @Override
    public List<RyQuiz> selectRyQuizList(RyQuiz quiz)
    {
        return quizMapper.selectRyQuizList(quiz);
    }

    /**
     * 新增测验
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertRyQuiz(RyQuiz quiz)
    {
        if (quiz.getStatus() == null || quiz.getStatus().isEmpty())
        {
            quiz.setStatus("0");
        }
        return quizMapper.insertRyQuiz(quiz);
    }

    /**
     * 修改测验
     */
    @Override
    public int updateRyQuiz(RyQuiz quiz)
    {
        return quizMapper.updateRyQuiz(quiz);
    }

    /**
     * 删除测验
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteRyQuizByIds(Long[] quizIds)
    {
        optionMapper.deleteByQuizIds(quizIds);
        questionMapper.deleteByQuizIds(quizIds);
        return quizMapper.deleteRyQuizByIds(quizIds);
    }

    /**
     * 扩展功能一：随机抽题组卷。
     * 从来源测验按题型随机抽题，连同选项复制到新测验，形成一份可直接发布的随堂测验。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long generateQuiz(QuizGenerateDto dto, String createBy)
    {
        List<RyQuestion> source = questionService.selectByQuizId(dto.getSourceQuizId());
        List<RyQuestion> selected = new ArrayList<>();
        append(selected, source, "1", dto.getSingleCount());
        append(selected, source, "2", dto.getMultipleCount());
        append(selected, source, "3", dto.getJudgeCount());
        if (selected.isEmpty())
        {
            throw new RuntimeException("未抽到任何题目，请检查抽题数量与题库");
        }
        RyQuiz quiz = new RyQuiz();
        quiz.setCourseId(dto.getCourseId());
        quiz.setQuizTitle(dto.getQuizTitle());
        quiz.setQuizTime(dto.getQuizTime() == null ? 10 : dto.getQuizTime());
        quiz.setStartTime(dto.getStartTime());
        quiz.setEndTime(dto.getEndTime());
        quiz.setStatus("1");
        quiz.setRemark(dto.getRemark());
        quiz.setCreateBy(createBy);
        quizMapper.insertRyQuiz(quiz);

        List<RyQuestionOption> allOptions = new ArrayList<>();
        int sort = 1;
        for (RyQuestion old : selected)
        {
            RyQuestion copy = new RyQuestion();
            copy.setQuizId(quiz.getQuizId());
            copy.setQuestionContent(old.getQuestionContent());
            copy.setQuestionType(old.getQuestionType());
            copy.setScore(old.getScore());
            copy.setSort(sort++);
            copy.setStatus("0");
            copy.setCreateBy(createBy);
            questionMapper.insertRyQuestion(copy);
            if (old.getOptions() != null)
            {
                for (RyQuestionOption sourceOption : old.getOptions())
                {
                    RyQuestionOption option = new RyQuestionOption();
                    option.setQuestionId(copy.getQuestionId());
                    option.setOptionLabel(sourceOption.getOptionLabel());
                    option.setOptionContent(sourceOption.getOptionContent());
                    option.setIsAnswer(sourceOption.getIsAnswer());
                    option.setSort(sourceOption.getSort());
                    allOptions.add(option);
                }
            }
        }
        if (!allOptions.isEmpty())
        {
            optionMapper.insertBatch(allOptions);
        }
        return quiz.getQuizId();
    }

    private void append(List<RyQuestion> target, List<RyQuestion> source, String type, Integer count)
    {
        int need = count == null ? 0 : count;
        if (need <= 0)
        {
            return;
        }
        List<RyQuestion> candidates = new ArrayList<>();
        for (RyQuestion q : source)
        {
            if (type.equals(q.getQuestionType()))
            {
                candidates.add(q);
            }
        }
        if (candidates.size() < need)
        {
            throw new RuntimeException("题型 " + type + " 的可用题目不足，需要 " + need + " 道，实际 " + candidates.size() + " 道");
        }
        Collections.shuffle(candidates);
        target.addAll(candidates.subList(0, need));
    }
}
