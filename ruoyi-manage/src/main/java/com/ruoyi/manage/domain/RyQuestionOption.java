package com.ruoyi.manage.domain;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.annotation.Excel.ColumnType;
import com.ruoyi.common.core.domain.BaseEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 题目选项对象 ry_question_option
 * 
 * @author 莫淼玲
 * @date 2026-12-21
 */
public class RyQuestionOption extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 选项ID */
    @Excel(name = "选项ID", cellType = ColumnType.NUMERIC)
    private Long optionId;

    /** 题目ID */
    @Excel(name = "题目ID", cellType = ColumnType.NUMERIC)
    @NotNull(message = "题目不能为空")
    private Long questionId;

    /** 选项标识（A/B/C/D） */
    @NotBlank(message = "选项标识不能为空")
    private String optionLabel;

    /** 选项内容 */
    @NotBlank(message = "选项内容不能为空")
    private String optionContent;

    /** 是否正确答案（0否 1是） */
    @Excel(name = "是否正确答案", readConverterExp = "0=正常,1=停用")
    private String isAnswer;

    /** 排序 */
    @Excel(name = "排序", cellType = ColumnType.NUMERIC)
    private Integer sort;

    public void setOptionId(Long optionId) 
    {
        this.optionId = optionId;
    }

    public Long getOptionId() 
    {
        return optionId;
    }

    public void setQuestionId(Long questionId) 
    {
        this.questionId = questionId;
    }

    public Long getQuestionId() 
    {
        return questionId;
    }

    public void setOptionLabel(String optionLabel) 
    {
        this.optionLabel = optionLabel;
    }

    public String getOptionLabel() 
    {
        return optionLabel;
    }

    public void setOptionContent(String optionContent) 
    {
        this.optionContent = optionContent;
    }

    public String getOptionContent() 
    {
        return optionContent;
    }

    public void setIsAnswer(String isAnswer) 
    {
        this.isAnswer = isAnswer;
    }

    public String getIsAnswer() 
    {
        return isAnswer;
    }

    public void setSort(Integer sort) 
    {
        this.sort = sort;
    }

    public Integer getSort() 
    {
        return sort;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("optionId", getOptionId())
            .append("questionId", getQuestionId())
            .append("optionLabel", getOptionLabel())
            .append("optionContent", getOptionContent())
            .append("isAnswer", getIsAnswer())
            .append("sort", getSort())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
