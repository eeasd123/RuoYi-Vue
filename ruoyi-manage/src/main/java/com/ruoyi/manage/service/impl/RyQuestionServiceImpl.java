package com.ruoyi.manage.service.impl;

import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.manage.domain.RyQuestion;
import com.ruoyi.manage.domain.RyQuestionOption;
import com.ruoyi.manage.domain.vo.QuizExamQuestion;
import com.ruoyi.manage.mapper.RyQuestionMapper;
import com.ruoyi.manage.mapper.RyQuestionOptionMapper;
import com.ruoyi.manage.service.IRyQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
/**
 * 题目Service业务层处理
 * 
 * @author 莫淼玲
 * @date 2026-12-21
 */
public class RyQuestionServiceImpl implements IRyQuestionService
{
    @Autowired
    private RyQuestionMapper questionMapper;

    @Autowired
    private RyQuestionOptionMapper optionMapper;

    @Override
    public RyQuestion selectRyQuestionById(Long questionId)
    {
        RyQuestion question = questionMapper.selectRyQuestionById(questionId);
        if (question != null)
        {
            question.setOptions(optionMapper.selectByQuestionId(questionId));
        }
        return question;
    }

    /**
     * 查询题目列表
     */
    @Override
    public List<RyQuestion> selectRyQuestionList(RyQuestion question)
    {
        return questionMapper.selectRyQuestionList(question);
    }

    @Override
    public List<RyQuestion> selectByQuizId(Long quizId)
    {
        List<RyQuestion> list = questionMapper.selectByQuizId(quizId);
        fillOptions(list);
        return list;
    }

    /**
     * 新增题目
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertRyQuestion(RyQuestion question)
    {
        if (StringUtils.isEmpty(question.getStatus()))
        {
            question.setStatus("0");
        }
        if (question.getScore() == null)
        {
            question.setScore(5);
        }
        if (question.getSort() == null)
        {
            question.setSort(0);
        }
        int rows = questionMapper.insertRyQuestion(question);
        saveOptions(question);
        return rows;
    }

    /**
     * 修改题目
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateRyQuestion(RyQuestion question)
    {
        int rows = questionMapper.updateRyQuestion(question);
        optionMapper.deleteByQuestionId(question.getQuestionId());
        saveOptions(question);
        return rows;
    }

    /**
     * 删除题目
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteRyQuestionByIds(Long[] questionIds)
    {
        List<Long> ids = java.util.Arrays.asList(questionIds);
        optionMapper.deleteByQuestionIds(ids);
        return questionMapper.deleteRyQuestionByIds(questionIds);
    }

    /**
     * 扩展功能：学生端题目视图，只保留选项内容，不返回 is_answer。
     */
    @Override
    public List<QuizExamQuestion> getExamQuestions(Long quizId)
    {
        List<RyQuestion> questions = selectByQuizId(quizId);
        List<QuizExamQuestion> result = new ArrayList<>();
        for (RyQuestion q : questions)
        {
            QuizExamQuestion vo = new QuizExamQuestion();
            vo.setQuestionId(q.getQuestionId());
            vo.setQuestionType(q.getQuestionType());
            vo.setQuestionContent(q.getQuestionContent());
            vo.setScore(q.getScore());
            vo.setSort(q.getSort());
            List<QuizExamQuestion.OptionVO> options = new ArrayList<>();
            if (q.getOptions() != null)
            {
                for (RyQuestionOption o : q.getOptions())
                {
                    QuizExamQuestion.OptionVO ov = new QuizExamQuestion.OptionVO();
                    ov.setOptionLabel(o.getOptionLabel());
                    ov.setOptionContent(o.getOptionContent());
                    options.add(ov);
                }
            }
            vo.setOptions(options);
            result.add(vo);
        }
        return result;
    }

    private void fillOptions(List<RyQuestion> questions)
    {
        if (questions == null || questions.isEmpty())
        {
            return;
        }
        List<Long> questionIds = questions.stream().map(RyQuestion::getQuestionId).collect(Collectors.toList());
        Map<Long, List<RyQuestionOption>> grouped = optionMapper.selectByQuestionIds(questionIds).stream()
                .collect(Collectors.groupingBy(RyQuestionOption::getQuestionId));
        for (RyQuestion q : questions)
        {
            q.setOptions(grouped.getOrDefault(q.getQuestionId(), Collections.emptyList()));
        }
    }

    private void saveOptions(RyQuestion question)
    {
        if (question.getOptions() == null || question.getOptions().isEmpty())
        {
            return;
        }
        int index = 1;
        for (RyQuestionOption option : question.getOptions())
        {
            option.setQuestionId(question.getQuestionId());
            if (StringUtils.isEmpty(option.getIsAnswer()))
            {
                option.setIsAnswer("0");
            }
            if (option.getSort() == null)
            {
                option.setSort(index);
            }
            index++;
        }
        optionMapper.insertBatch(question.getOptions());
    }
}
