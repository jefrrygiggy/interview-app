package com.interview.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class DebriefDTO {
    @Size(max = 100, message = "已掌握题目ID列表不能超过100个")
    private List<Long> masteredQuestionIds;
    @Size(max = 100, message = "不会的题目ID列表不能超过100个")
    private List<Long> unknownQuestionIds;
    @Size(max = 100, message = "需关注的题目ID列表不能超过100个")
    private List<Long> watchQuestionIds;
}
