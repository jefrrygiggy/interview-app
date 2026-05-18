package com.interview.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MockFinishDTO {
    @NotNull(message = "sessionId 不能为空")
    private Long sessionId;
}
