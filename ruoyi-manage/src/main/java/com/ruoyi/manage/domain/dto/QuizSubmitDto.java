package com.ruoyi.manage.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 提交答卷请求参数
 *
 * @author 莫淼玲
 */
@Data
public class QuizSubmitDto
{
    /** 答题记录ID */
    @NotNull(message = "答题记录不能为空")
    private Long recordId;

    /** 作答列表 */
    private List<AnswerItem> answers;

    @Data
    public static class AnswerItem
    {
        /** 题目ID */
        @NotNull(message = "题目不能为空")
        private Long questionId;

        /** 选择的选项标识，如 A / AB */
        private List<String> optionLabels;
    }
}
