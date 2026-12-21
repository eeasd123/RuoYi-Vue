package com.ruoyi.manage.mapper;

import com.ruoyi.manage.domain.RyQuestionOption;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 题目选项Mapper接口
 * 
 * @author 莫淼玲
 * @date 2026-12-21
 */
public interface RyQuestionOptionMapper
{
    /**
     * 查询题目选项
     *
     * @param questionId 题目选项主键
     * @return 题目选项
     */
    List<RyQuestionOption> selectByQuestionId(@Param("questionId") Long questionId);

    /**
     * 查询题目选项
     *
     * @param questionIds 题目选项主键
     * @return 题目选项
     */
    List<RyQuestionOption> selectByQuestionIds(@Param("questionIds") List<Long> questionIds);

    /**
     * 新增题目选项
     *
     * @param list 题目选项
     * @return 结果
     */
    int insertBatch(@Param("list") List<RyQuestionOption> list);

    /**
     * 删除题目选项信息
     *
     * @param questionId 题目选项主键
     * @return 结果
     */
    int deleteByQuestionId(@Param("questionId") Long questionId);

    /**
     * 删除题目选项信息
     *
     * @param questionIds 题目选项主键
     * @return 结果
     */
    int deleteByQuestionIds(@Param("questionIds") List<Long> questionIds);

    /**
     * 删除题目选项信息
     *
     * @param quizIds 题目选项主键
     * @return 结果
     */
    int deleteByQuizIds(Long[] quizIds);
}
