package com.ruoyi.manage.mapper;

import com.ruoyi.manage.domain.RyCourse;

import java.util.List;

/**
 * 课程Mapper接口
 * 
 * @author 莫淼玲
 * @date 2026-12-21
 */
public interface RyCourseMapper
{
    /**
     * 查询课程
     *
     * @param courseId 课程主键
     * @return 课程
     */
    RyCourse selectRyCourseById(Long courseId);

    /**
     * 查询课程列表
     *
     * @param course 课程
     * @return 课程集合
     */
    List<RyCourse> selectRyCourseList(RyCourse course);

    /**
     * 新增课程
     *
     * @param course 课程
     * @return 结果
     */
    int insertRyCourse(RyCourse course);

    /**
     * 修改课程
     *
     * @param course 课程
     * @return 结果
     */
    int updateRyCourse(RyCourse course);

    /**
     * 批量删除课程
     *
     * @param courseIds 需要删除的课程主键集合
     * @return 结果
     */
    int deleteRyCourseByIds(Long[] courseIds);

    int countQuizByCourseId(Long courseId);
}
