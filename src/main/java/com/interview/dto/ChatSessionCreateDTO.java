package com.interview.dto;

import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class ChatSessionCreateDTO {
    private Long questionId;
    @Pattern(regexp = "FREE|QUESTION|MOCK_INTERVIEW", message = "sessionType 不合法")
    private String sessionType;
}
