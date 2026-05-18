package com.interview.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalTime;

@Data
public class ReminderCreateDTO {
    @NotBlank(message = "提醒标题不能为空")
    @Size(max = 200, message = "标题不能超过200字")
    private String title;
    @Size(max = 1000, message = "内容不能超过1000字")
    private String content;
    @NotNull(message = "提醒时间不能为空")
    private LocalTime remindTime;
    private String repeatType;
    private String repeatDays;
}
