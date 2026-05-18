package com.interview.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class FocusInterruptDTO {
    @NotNull(message = "sessionId 不能为空")
    private Long sessionId;
    @Size(max = 100, message = "来源任务不能超过100字")
    private String fromTask;
    @Size(max = 100, message = "目标任务不能超过100字")
    private String toTask;
    @Size(max = 500, message = "中断原因不能超过500字")
    private String reason;
}
