package com.interview.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class MockStartDTO {
    private String scope;
    @Size(max = 10, message = "标签数量不能超过10个")
    private List<String> tags;
    private String statusFilter;
    @Min(value = 1, message = "题目数量最少1道")
    @Max(value = 50, message = "题目数量最多50道")
    private Integer questionCount;
}
