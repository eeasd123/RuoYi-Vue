package com.ruoyi.manage.service;

import java.util.Map;

/**
 * 成绩统计Service接口
 * 
 * @author 莫淼玲
 * @date 2026-12-21
 */
public interface IQuizStatisticsService
{
    /** 按测验统计参与人数、平均分、最高分、最低分、及格率 */
    Map<String, Object> quizStatistics(Long quizId);
}
