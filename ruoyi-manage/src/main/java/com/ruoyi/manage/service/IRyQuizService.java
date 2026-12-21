package com.ruoyi.manage.service;

import com.ruoyi.manage.domain.RyQuiz;
import com.ruoyi.manage.domain.dto.QuizGenerateDto;

import java.util.List;

/**
 * 测验Service接口
 * 
 * @author 莫淼玲
 * @date 2026-12-21
 */
public interface IRyQuizService
{
    /**
     * 查询测验
     *
     * @param quizId 测验主键
     * @return 测验
     */
    RyQuiz selectRyQuizById(Long quizId);

    /**
     * 查询测验列表
     *
     * @param quiz 测验
     * @return 测验集合
     */
    List<RyQuiz> selectRyQuizList(RyQuiz quiz);

    /**
     * 新增测验
     *
     * @param quiz 测验
     * @return 结果
     */
    int insertRyQuiz(RyQuiz quiz);

    /**
     * 修改测验
     *
     * @param quiz 测验
     * @return 结果
     */
    int updateRyQuiz(RyQuiz quiz);

    /**
     * 批量删除测验
     *
     * @param quizIds 需要删除的测验主键集合
     * @return 结果
     */
    int deleteRyQuizByIds(Long[] quizIds);

    /**
     * 扩展功能：从来源测验随机抽题，生成一份新测验
     */
    Long generateQuiz(QuizGenerateDto dto, String createBy);
}
