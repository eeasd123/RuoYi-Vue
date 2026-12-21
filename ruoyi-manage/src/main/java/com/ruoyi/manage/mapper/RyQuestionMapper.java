package com.ruoyi.manage.mapper;

import com.ruoyi.manage.domain.RyQuestion;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 题目Mapper接口
 * 
 * @author 莫淼玲
 * @date 2026-12-21
 */
public interface RyQuestionMapper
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
    List<RyQuestion> selectByQuizId(@Param("quizId") Long quizId);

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

    /**
     * 删除题目信息
     *
     * @param quizIds 题目主键
     * @return 结果
     */
    int deleteByQuizIds(Long[] quizIds);

    int countByQuizId(@Param("quizId") Long quizId);
}
