package com.ruoyi.manage.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Date;

/**
 * 随机抽题组卷请求参数：从来源测验抽题，生成一份新测验
 *
 * @author 莫淼玲
 */
@Data
public class QuizGenerateDto
{
    /** 来源测验ID（题库测验） */
    @NotNull(message = "来源测验不能为空")
    private Long sourceQuizId;

    /** 新测验所属课程ID */
    @NotNull(message = "课程不能为空")
    private Long courseId;

    /** 新测验标题 */
    @NotBlank(message = "测验标题不能为空")
    private String quizTitle;

    /** 限时分钟 */
    private Integer quizTime;

    /** 抽取单选题数量 */
    private Integer singleCount;

    /** 抽取多选题数量 */
    private Integer multipleCount;

    /** 抽取判断题数量 */
    private Integer judgeCount;

    /** 开放时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    /** 截止时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    /** 备注 */
    private String remark;
}
