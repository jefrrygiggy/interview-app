package com.interview.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class FocusEndDTO {
    @NotNull(message = "sessionId 不能为空")
    private Long sessionId;
    @Min(value = 0, message = "番茄钟数量不能为负数")
    private Integer pomodoroCount;
}
