package com.interview.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class QuestionUpdateDTO {
    @Size(max = 2000, message = "题目内容不能超过2000字")
    private String questionText;
    @Size(max = 5000, message = "我的回答不能超过5000字")
    private String myAnswer;
    @Size(max = 10, message = "标签数量不能超过10个")
    private List<String> tags;
}
