package com.interview.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MockAnswerDTO {
    @NotNull(message = "sessionId 不能为空")
    private Long sessionId;
    @NotNull(message = "questionId 不能为空")
    private Long questionId;
    @NotBlank(message = "回答内容不能为空")
    @Size(max = 5000, message = "回答内容不能超过5000字")
    private String answer;
}
