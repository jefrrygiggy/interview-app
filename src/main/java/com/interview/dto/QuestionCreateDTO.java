package com.interview.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class QuestionCreateDTO {
    @NotBlank(message = "题目内容不能为空")
    @Size(max = 2000, message = "题目内容不能超过2000字")
    private String questionText;
    @Size(max = 5000, message = "我的回答不能超过5000字")
    private String myAnswer;
    private Long noteId;
    @Size(max = 10, message = "标签数量不能超过10个")
    private List<String> tags;
}
