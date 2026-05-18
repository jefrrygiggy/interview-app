package com.interview.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("tb_question_relation")
public class QuestionRelation {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long questionId;
    private Long relatedQuestionId;
    private String relationType;
    private LocalDateTime createdAt;
}
