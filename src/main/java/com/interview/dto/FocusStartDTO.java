package com.interview.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class FocusStartDTO {
    @NotBlank(message = "任务类型不能为空")
    @Size(max = 50, message = "任务类型不能超过50字")
    private String taskType;
    @Size(max = 200, message = "任务描述不能超过200字")
    private String taskDesc;
}
