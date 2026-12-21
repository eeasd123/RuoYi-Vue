package com.ruoyi.manage.service;

import com.ruoyi.manage.domain.RyQuizRecord;
import com.ruoyi.manage.domain.dto.QuizSubmitDto;

import java.util.List;
import java.util.Map;

/**
 * 答题记录Service接口
 * 
 * @author 莫淼玲
 * @date 2026-12-21
 */
public interface IRyQuizRecordService
{
    /**
     * 查询答题记录
     *
     * @param recordId 答题记录主键
     * @return 答题记录
     */
    RyQuizRecord selectRyQuizRecordById(Long recordId);

    /**
     * 查询答题记录列表
     *
     * @param record 答题记录
     * @return 答题记录集合
     */
    List<RyQuizRecord> selectRyQuizRecordList(RyQuizRecord record);

    /**
     * 新增答题记录
     *
     * @param record 答题记录
     * @return 结果
     */
    int insertRyQuizRecord(RyQuizRecord record);

    /**
     * 修改答题记录
     *
     * @param record 答题记录
     * @return 结果
     */
    int updateRyQuizRecord(RyQuizRecord record);

    /**
     * 批量删除答题记录
     *
     * @param recordIds 需要删除的答题记录主键集合
     * @return 结果
     */
    int deleteRyQuizRecordByIds(Long[] recordIds);

    /** 开始答题：同一学生对同一测验只生成一条记录 */
    RyQuizRecord startAnswer(Long quizId, Long userId);

    /** 交卷自动判分 */
    Map<String, Object> submitAnswer(QuizSubmitDto dto, Long userId);

    /** 我的答题记录 */
    List<RyQuizRecord> selectMyRecords(Long userId);

    /**
     * 答卷详情：回放题目与正确答案。
     * enforceUserId 为空表示不校验归属（教师/管理员查看任意答卷）；
     * 非空时仅允许该用户查看自己的答卷（学生）。
     */
    Map<String, Object> selectRecordDetail(Long recordId, Long enforceUserId);
}
