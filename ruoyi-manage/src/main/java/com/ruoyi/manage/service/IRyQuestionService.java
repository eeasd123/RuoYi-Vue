package com.ruoyi.manage.service;

import com.ruoyi.manage.domain.RyQuestion;
import com.ruoyi.manage.domain.vo.QuizExamQuestion;

import java.util.List;

/**
 * 题目Service接口
 * 
 * @author 莫淼玲
 * @date 2026-12-21
 */
public interface IRyQuestionService
{
    /**
     * 查询题目
     *
     * @param questionId 题目主键
     * @return 题目
     */
    RyQuestion selectRyQuestionById(Long questionId);

    /**
     * 查询题目列表
     *
     * @param question 题目
     * @return 题目集合
     */
    List<RyQuestion> selectRyQuestionList(RyQuestion question);

    /**
     * 查询题目
     *
     * @param quizId 题目主键
     * @return 题目
     */
    List<RyQuestion> selectByQuizId(Long quizId);

    /**
     * 新增题目
     *
     * @param question 题目
     * @return 结果
     */
    int insertRyQuestion(RyQuestion question);

    /**
     * 修改题目
     *
     * @param question 题目
     * @return 结果
     */
    int updateRyQuestion(RyQuestion question);

    /**
     * 批量删除题目
     *
     * @param questionIds 需要删除的题目主键集合
     * @return 结果
     */
    int deleteRyQuestionByIds(Long[] questionIds);

    /** 学生端题目视图（不含正确答案） */
    List<QuizExamQuestion> getExamQuestions(Long quizId);
}
