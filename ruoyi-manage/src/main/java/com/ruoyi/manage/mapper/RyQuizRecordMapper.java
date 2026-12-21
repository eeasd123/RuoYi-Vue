package com.ruoyi.manage.mapper;

import com.ruoyi.manage.domain.RyQuizRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 答题记录Mapper接口
 * 
 * @author 莫淼玲
 * @date 2026-12-21
 */
public interface RyQuizRecordMapper
{
    /**
     * 查询答题记录
     *
     * @param recordId 答题记录主键
     * @return 答题记录
     */
    RyQuizRecord selectRyQuizRecordById(Long recordId);

    /**
     * 查询答题记录
     *
     * @param userId 答题记录主键
     * @return 答题记录
     */
    RyQuizRecord selectByQuizAndUser(@Param("quizId") Long quizId, @Param("userId") Long userId);

    /**
     * 查询答题记录列表
     *
     * @param record 答题记录
     * @return 答题记录集合
     */
    List<RyQuizRecord> selectRyQuizRecordList(RyQuizRecord record);

    /**
     * 查询答题记录
     *
     * @param quizId 答题记录主键
     * @return 答题记录
     */
    List<RyQuizRecord> selectByQuizId(@Param("quizId") Long quizId);

    /**
     * 查询答题记录
     *
     * @param userId 答题记录主键
     * @return 答题记录
     */
    List<RyQuizRecord> selectByUserId(@Param("userId") Long userId);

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
}
