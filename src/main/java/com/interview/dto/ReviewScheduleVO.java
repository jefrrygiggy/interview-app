package com.interview.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ReviewScheduleVO {
    private Long id;
    private Long questionId;
    private Integer reviewCount;
    private LocalDate nextReviewDate;
    private LocalDate lastReviewDate;
    private String status;
    private LocalDateTime createdAt;
}
