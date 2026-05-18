package com.interview.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MarkUnknownRequestDTO {
    @NotNull(message = "sessionId 不能为空")
    private Long sessionId;

    /** 用户选中的文字，不为空时用它做题干；为空时回退取最后一条用户消息 */
    private String questionText;
}
