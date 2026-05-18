package com.interview.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("tb_review_schedule")
public class ReviewSchedule {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long questionId;
    private Integer reviewCount;
    private LocalDate nextReviewDate;
    private LocalDate lastReviewDate;
    private String status;
    private LocalDateTime createdAt;
}
