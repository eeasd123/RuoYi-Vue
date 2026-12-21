package com.ruoyi.manage.domain;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.annotation.Excel.ColumnType;
import com.ruoyi.common.core.domain.BaseEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 题目对象 ry_question
 * 
 * @author 莫淼玲
 * @date 2026-12-21
 */
public class RyQuestion extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 题目ID */
    @Excel(name = "题目ID", cellType = ColumnType.NUMERIC)
    private Long questionId;

    /** 测验ID */
    @Excel(name = "测验ID", cellType = ColumnType.NUMERIC)
    @NotNull(message = "所属测验不能为空")
    private Long quizId;

    /** 测验标题 */
    private String quizTitle;

    /** 题目内容 */
    @NotBlank(message = "题干不能为空")
    private String questionContent;

    /** 题目类型（1单选 2多选 3判断） */
    @Excel(name = "题目类型", readConverterExp = "0=正常,1=停用")
    @NotBlank(message = "题型不能为空")
    private String questionType;

    /** 分值 */
    @Excel(name = "分值", cellType = ColumnType.NUMERIC)
    private Integer score;

    /** 排序 */
    @Excel(name = "排序", cellType = ColumnType.NUMERIC)
    private Integer sort;

    /** 状态 */
    @Excel(name = "状态", readConverterExp = "0=正常,1=停用")
    private String status;

    /** 选项信息 */
    @Excel(name = "选项信息")
    private List<RyQuestionOption> options;

    public void setQuestionId(Long questionId) 
    {
        this.questionId = questionId;
    }

    public Long getQuestionId() 
    {
        return questionId;
    }

    public void setQuizId(Long quizId) 
    {
        this.quizId = quizId;
    }

    public Long getQuizId() 
    {
        return quizId;
    }

    public void setQuizTitle(String quizTitle) 
    {
        this.quizTitle = quizTitle;
    }

    public String getQuizTitle() 
    {
        return quizTitle;
    }

    public void setQuestionContent(String questionContent) 
    {
        this.questionContent = questionContent;
    }

    public String getQuestionContent() 
    {
        return questionContent;
    }

    public void setQuestionType(String questionType) 
    {
        this.questionType = questionType;
    }

    public String getQuestionType() 
    {
        return questionType;
    }

    public void setScore(Integer score) 
    {
        this.score = score;
    }

    public Integer getScore() 
    {
        return score;
    }

    public void setSort(Integer sort) 
    {
        this.sort = sort;
    }

    public Integer getSort() 
    {
        return sort;
    }

    public void setStatus(String status) 
    {
        this.status = status;
    }

    public String getStatus() 
    {
        return status;
    }

    public void setOptions(List<RyQuestionOption> options) 
    {
        this.options = options;
    }

    public List<RyQuestionOption> getOptions() 
    {
        return options;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("questionId", getQuestionId())
            .append("quizId", getQuizId())
            .append("quizTitle", getQuizTitle())
            .append("questionContent", getQuestionContent())
            .append("questionType", getQuestionType())
            .append("score", getScore())
            .append("sort", getSort())
            .append("status", getStatus())
            .append("options", getOptions())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
