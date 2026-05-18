package com.interview.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FocusSessionVO {
    private Long id;
    private String taskType;
    private String taskDesc;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer durationMinutes;
    private Integer pomodoroCount;
    private String status;
    private LocalDateTime createdAt;
}
