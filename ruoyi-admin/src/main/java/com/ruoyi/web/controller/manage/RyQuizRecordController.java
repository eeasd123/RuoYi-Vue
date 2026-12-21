package com.ruoyi.web.controller.manage;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.manage.domain.RyQuizRecord;
import com.ruoyi.manage.domain.dto.QuizSubmitDto;
import com.ruoyi.manage.service.IRyQuizRecordService;
import com.ruoyi.manage.service.IRyQuestionService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 在线答题与答题记录
 *
 * @author 莫淼玲
 * @date 2026-12-21
 */
@RestController
@RequestMapping("/system/record")
public class RyQuizRecordController extends BaseController
{
    @Autowired
    private IRyQuizRecordService recordService;

    @Autowired
    private IRyQuestionService questionService;

    /**
     * 查询答题记录列表
     */
    @PreAuthorize("@ss.hasPermi('system:record:list')")
    @GetMapping("/list")
    public TableDataInfo list(RyQuizRecord record)
    {
        applyDataScope(record);
        startPage();
        return getDataTable(recordService.selectRyQuizRecordList(record));
    }

    /**
     * 数据隔离：学生仅能查看自己的答题记录，教师/管理员可查看全部。
     * 需求依据：同一角色的两个学生账号，看到的答题记录数据必须不同。
     */
    private void applyDataScope(RyQuizRecord record)
    {
        if (isStudent())
        {
            record.setUserId(getUserId());
        }
    }

    private boolean isStudent()
    {
        return !SecurityUtils.isAdmin() && SecurityUtils.hasRole("student");
    }

    @PreAuthorize("@ss.hasPermi('system:record:list')")
    @GetMapping("/my")
    public AjaxResult myRecords()
    {
        return success(recordService.selectMyRecords(getUserId()));
    }

    /**
     * 导出答题记录列表
     */
    @PreAuthorize("@ss.hasPermi('system:record:export')")
    @Log(title = "答题记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, RyQuizRecord record)
    {
        applyDataScope(record);
        ExcelUtil<RyQuizRecord> util = new ExcelUtil<RyQuizRecord>(RyQuizRecord.class);
        util.exportExcel(response, recordService.selectRyQuizRecordList(record), "答题记录数据");
    }

    /**
     * 获取答题记录详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:record:list')")
    @GetMapping("/{recordId}")
    public AjaxResult getInfo(@PathVariable Long recordId)
    {
        RyQuizRecord record = recordService.selectRyQuizRecordById(recordId);
        if (isStudent() && record != null && !getUserId().equals(record.getUserId()))
        {
            return error("无权查看他人的答题记录");
        }
        return success(record);
    }

    /**
     * 扩展功能：开始答题
     */
    @PreAuthorize("@ss.hasPermi('system:record:answer')")
    @Log(title = "在线答题", businessType = BusinessType.INSERT)
    @PostMapping("/start/{quizId}")
    public AjaxResult start(@PathVariable Long quizId)
    {
        return success(recordService.startAnswer(quizId, getUserId()));
    }

    /**
     * 学生端试卷题目（不含正确答案）
     */
    @PreAuthorize("@ss.hasPermi('system:record:answer')")
    @GetMapping("/quiz/{quizId}")
    public AjaxResult quizQuestions(@PathVariable Long quizId)
    {
        return success(questionService.getExamQuestions(quizId));
    }

    /**
     * 扩展功能：交卷自动判分
     */
    @PreAuthorize("@ss.hasPermi('system:record:answer')")
    @Log(title = "在线答题", businessType = BusinessType.UPDATE)
    @PostMapping("/submit")
    public AjaxResult submit(@Valid @RequestBody QuizSubmitDto dto)
    {
        return success(recordService.submitAnswer(dto, getUserId()));
    }

    /**
     * 获取答题记录详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:record:list')")
    @GetMapping("/detail/{recordId}")
    public AjaxResult detail(@PathVariable Long recordId)
    {
        // 学生仅可查看自己的答卷，教师/管理员可查看任意学生的答卷
        Long enforceUserId = isStudent() ? getUserId() : null;
        return success(recordService.selectRecordDetail(recordId, enforceUserId));
    }

    /**
     * 删除答题记录
     */
    @PreAuthorize("@ss.hasPermi('system:record:remove')")
    @Log(title = "答题记录", businessType = BusinessType.DELETE)
    @DeleteMapping("/{recordIds}")
    public AjaxResult remove(@PathVariable Long[] recordIds)
    {
        return toAjax(recordService.deleteRyQuizRecordByIds(recordIds));
    }
}
