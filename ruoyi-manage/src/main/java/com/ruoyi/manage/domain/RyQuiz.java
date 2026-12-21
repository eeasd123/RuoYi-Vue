package com.ruoyi.manage.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.annotation.Excel.ColumnType;
import com.ruoyi.common.core.domain.BaseEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Date;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 测验对象 ry_quiz
 * 
 * @author 莫淼玲
 * @date 2026-12-21
 */
public class RyQuiz extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 测验ID */
    @Excel(name = "测验ID", cellType = ColumnType.NUMERIC)
    private Long quizId;

    /** 课程ID */
    @Excel(name = "课程ID", cellType = ColumnType.NUMERIC)
    @NotNull(message = "课程不能为空")
    private Long courseId;

    /** 课程名称 */
    private String courseName;

    /** 测验标题 */
    @NotBlank(message = "测验标题不能为空")
    private String quizTitle;

    /** 测验时长（分钟） */
    @Excel(name = "测验时长", cellType = ColumnType.NUMERIC)
    private Integer quizTime;

    /** 开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    /** 结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    /** 状态（0未开始 1进行中 2已结束） */
    @Excel(name = "状态", readConverterExp = "0=正常,1=停用")
    private String status;

    /** 题目数量 */
    @Excel(name = "题目数量", cellType = ColumnType.NUMERIC)
    private Integer questionCount;

    /** 总分 */
    @Excel(name = "总分", cellType = ColumnType.NUMERIC)
    private Integer totalScore;

    public void setQuizId(Long quizId) 
    {
        this.quizId = quizId;
    }

    public Long getQuizId() 
    {
        return quizId;
    }

    public void setCourseId(Long courseId) 
    {
        this.courseId = courseId;
    }

    public Long getCourseId() 
    {
        return courseId;
    }

    public void setCourseName(String courseName) 
    {
        this.courseName = courseName;
    }

    public String getCourseName() 
    {
        return courseName;
    }

    public void setQuizTitle(String quizTitle) 
    {
        this.quizTitle = quizTitle;
    }

    public String getQuizTitle() 
    {
        return quizTitle;
    }

    public void setQuizTime(Integer quizTime) 
    {
        this.quizTime = quizTime;
    }

    public Integer getQuizTime() 
    {
        return quizTime;
    }

    public void setStartTime(Date startTime) 
    {
        this.startTime = startTime;
    }

    public Date getStartTime() 
    {
        return startTime;
    }

    public void setEndTime(Date endTime) 
    {
        this.endTime = endTime;
    }

    public Date getEndTime() 
    {
        return endTime;
    }

    public void setStatus(String status) 
    {
        this.status = status;
    }

    public String getStatus() 
    {
        return status;
    }

    public void setQuestionCount(Integer questionCount) 
    {
        this.questionCount = questionCount;
    }

    public Integer getQuestionCount() 
    {
        return questionCount;
    }

    public void setTotalScore(Integer totalScore) 
    {
        this.totalScore = totalScore;
    }

    public Integer getTotalScore() 
    {
        return totalScore;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("quizId", getQuizId())
            .append("courseId", getCourseId())
            .append("courseName", getCourseName())
            .append("quizTitle", getQuizTitle())
            .append("quizTime", getQuizTime())
            .append("startTime", getStartTime())
            .append("endTime", getEndTime())
            .append("status", getStatus())
            .append("questionCount", getQuestionCount())
            .append("totalScore", getTotalScore())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
