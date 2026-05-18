package com.interview.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class NoteCreateDTO {
    @NotBlank(message = "公司名不能为空")
    @Size(max = 100, message = "公司名不能超过100字")
    private String company;
    @NotBlank(message = "岗位不能为空")
    @Size(max = 100, message = "岗位不能超过100字")
    private String position;
    @NotNull(message = "面试日期不能为空")
    @PastOrPresent(message = "面试日期不能是未来")
    private LocalDate interviewDate;
    private Integer round;
    @Size(max = 200, message = "面试官风格描述不能超过200字")
    private String interviewerStyle;
    private Integer difficulty;
    private String result;
    @NotBlank(message = "面经内容不能为空")
    @Size(max = 10000, message = "面经内容不能超过10000字")
    private String content;
}
