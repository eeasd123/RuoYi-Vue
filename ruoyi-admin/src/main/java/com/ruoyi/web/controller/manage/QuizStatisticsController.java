package com.ruoyi.web.controller.manage;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.manage.service.IQuizStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 成绩统计
 *
 * @author 莫淼玲
 * @date 2026-12-21
 */
@RestController
@RequestMapping("/system/statistics")
public class QuizStatisticsController extends BaseController
{
    @Autowired
    private IQuizStatisticsService statisticsService;

    /**
     * 扩展功能：按测验统计成绩
     */
    @PreAuthorize("@ss.hasPermi('system:statistics:list')")
    @GetMapping("/quiz")
    public AjaxResult quizStatistics(@RequestParam Long quizId)
    {
        // 成绩统计仅教师/管理员可用；学生角色即使拿到菜单也不能越权访问
        if (!SecurityUtils.isAdmin() && SecurityUtils.hasRole("student"))
        {
            return error("无权查看成绩统计");
        }
        return success(statisticsService.quizStatistics(quizId));
    }
}
