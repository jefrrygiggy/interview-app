package com.interview.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class InboxConvertDTO {
    @NotBlank(message = "转换目标不能为空")
    @Pattern(regexp = "QUESTION|NOTE", message = "convertTo 只能是 QUESTION 或 NOTE")
    private String convertTo;
}
