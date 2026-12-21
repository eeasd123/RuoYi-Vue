package com.ruoyi.web.controller.manage;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.manage.domain.RyQuiz;
import com.ruoyi.manage.domain.dto.QuizGenerateDto;
import com.ruoyi.manage.service.IRyQuizService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 测验管理
 *
 * @author 莫淼玲
 * @date 2026-12-21
 */
@RestController
@RequestMapping("/system/quiz")
public class RyQuizController extends BaseController
{
    @Autowired
    private IRyQuizService quizService;

    /**
     * 查询测验列表
     */
    @PreAuthorize("@ss.hasPermi('system:quiz:list')")
    @GetMapping("/list")
    public TableDataInfo list(RyQuiz quiz)
    {
        startPage();
        return getDataTable(quizService.selectRyQuizList(quiz));
    }

    /**
     * 导出测验列表
     */
    @PreAuthorize("@ss.hasPermi('system:quiz:export')")
    @Log(title = "测验管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, RyQuiz quiz)
    {
        ExcelUtil<RyQuiz> util = new ExcelUtil<RyQuiz>(RyQuiz.class);
        util.exportExcel(response, quizService.selectRyQuizList(quiz), "测验数据");
    }

    /**
     * 获取测验详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:quiz:query')")
    @GetMapping("/{quizId}")
    public AjaxResult getInfo(@PathVariable Long quizId)
    {
        return success(quizService.selectRyQuizById(quizId));
    }

    /**
     * 新增测验
     */
    @PreAuthorize("@ss.hasPermi('system:quiz:add')")
    @Log(title = "测验管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody RyQuiz quiz)
    {
        quiz.setCreateBy(getUsername());
        return toAjax(quizService.insertRyQuiz(quiz));
    }

    /**
     * 修改测验
     */
    @PreAuthorize("@ss.hasPermi('system:quiz:edit')")
    @Log(title = "测验管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody RyQuiz quiz)
    {
        quiz.setUpdateBy(getUsername());
        return toAjax(quizService.updateRyQuiz(quiz));
    }

    /**
     * 删除测验
     */
    @PreAuthorize("@ss.hasPermi('system:quiz:remove')")
    @Log(title = "测验管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{quizIds}")
    public AjaxResult remove(@PathVariable Long[] quizIds)
    {
        return toAjax(quizService.deleteRyQuizByIds(quizIds));
    }

    /**
     * 扩展功能：随机抽题组卷
     */
    @PreAuthorize("@ss.hasPermi('system:quiz:generate')")
    @Log(title = "测验管理", businessType = BusinessType.INSERT)
    @PostMapping("/generate")
    public AjaxResult generate(@Valid @RequestBody QuizGenerateDto dto)
    {
        return success(quizService.generateQuiz(dto, getUsername()));
    }
}
