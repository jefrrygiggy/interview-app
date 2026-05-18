package com.interview.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalTime;

@Data
public class ReminderUpdateDTO {
    @Size(max = 200, message = "标题不能超过200字")
    private String title;
    @Size(max = 1000, message = "内容不能超过1000字")
    private String content;
    private LocalTime remindTime;
    private String repeatType;
    private String repeatDays;
}
