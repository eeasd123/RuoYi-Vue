package com.ruoyi.manage.service.impl;

import com.ruoyi.manage.domain.RyCourse;
import com.ruoyi.manage.mapper.RyCourseMapper;
import com.ruoyi.manage.service.IRyCourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
/**
 * 课程Service业务层处理
 * 
 * @author 莫淼玲
 * @date 2026-12-21
 */
public class RyCourseServiceImpl implements IRyCourseService
{
    @Autowired
    private RyCourseMapper courseMapper;

    @Override
    public RyCourse selectRyCourseById(Long courseId)
    {
        return courseMapper.selectRyCourseById(courseId);
    }

    /**
     * 查询课程列表
     */
    @Override
    public List<RyCourse> selectRyCourseList(RyCourse course)
    {
        return courseMapper.selectRyCourseList(course);
    }

    /**
     * 新增课程
     */
    @Override
    public int insertRyCourse(RyCourse course)
    {
        if (course.getStatus() == null || course.getStatus().isEmpty())
        {
            course.setStatus("0");
        }
        return courseMapper.insertRyCourse(course);
    }

    /**
     * 修改课程
     */
    @Override
    public int updateRyCourse(RyCourse course)
    {
        return courseMapper.updateRyCourse(course);
    }

    /**
     * 删除课程
     */
    @Override
    public int deleteRyCourseByIds(Long[] courseIds)
    {
        for (Long courseId : courseIds)
        {
            if (courseMapper.countQuizByCourseId(courseId) > 0)
            {
                throw new RuntimeException("课程下存在测验，不允许删除课程ID：" + courseId);
            }
        }
        return courseMapper.deleteRyCourseByIds(courseIds);
    }
}
