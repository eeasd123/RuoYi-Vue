package com.ruoyi.manage.domain.vo;

import lombok.Data;

import java.util.List;

/**
 * 学生端题目视图：不返回正确答案标记，防止答卷前泄题
 *
 * @author 莫淼玲
 */
@Data
public class QuizExamQuestion
{
    /** 题目ID */
    private Long questionId;

    /** 题型（1单选 2多选 3判断） */
    private String questionType;

    /** 题干 */
    private String questionContent;

    /** 分值 */
    private Integer score;

    /** 排序 */
    private Integer sort;

    /** 选项列表 */
    private List<OptionVO> options;

    @Data
    public static class OptionVO
    {
        /** 选项标识 */
        private String optionLabel;

        /** 选项内容 */
        private String optionContent;
    }
}
