package com.interview.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
public class ReminderVO {
    private Long id;
    private String title;
    private String content;
    private LocalTime remindTime;
    private String repeatType;
    private String repeatDays;
    private Integer isActive;
    private LocalDateTime createdAt;
}
