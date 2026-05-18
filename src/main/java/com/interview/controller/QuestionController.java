package com.interview.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.interview.common.Result;
import com.interview.dto.QuestionCreateDTO;
import com.interview.dto.QuestionUpdateDTO;
import com.interview.dto.QuestionVO;
import com.interview.entity.Question;
import com.interview.entity.QuestionRelation;
import com.interview.mapper.QuestionRelationMapper;
import com.interview.service.QuestionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/question")
@RequiredArgsConstructor
@Validated
public class QuestionController {

    private final QuestionService questionService;
    private final QuestionRelationMapper questionRelationMapper;

    @PostMapping
    public Result<QuestionVO> create(@Valid @RequestBody QuestionCreateDTO dto) {
        Question question = questionService.create(dto);
        return Result.success(toVO(question));
    }

    @PutMapping("/{id}")
    public Result<QuestionVO> update(@PathVariable Long id, @Valid @RequestBody QuestionUpdateDTO dto) {
        Question question = questionService.update(id, dto);
        return Result.success(toVO(question));
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        questionService.softDelete(id);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) String keyword) {
        Page<Question> result = questionService.listByPage(page, size, status, tag, keyword);
        List<QuestionVO> vos = result.getRecords().stream()
                .map(this::toVO)
                .collect(Collectors.toList());
        return Result.success(Map.of(
                "total", result.getTotal(),
                "pages", result.getPages(),
                "current", result.getCurrent(),
                "records", vos));
    }

    @GetMapping("/{id}")
    public Result<QuestionVO> detail(@PathVariable Long id) {
        Question question = questionService.getById(id);
        if (question == null) {
            return Result.fail(404, "题目不存在");
        }
        return Result.success(toVO(question));
    }

    @PutMapping("/{id}/status")
    public Result<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String status = body.get("status");
        questionService.updateStatus(id, status);
        return Result.success();
    }

    @GetMapping("/{id}/related")
    public Result<List<QuestionVO>> related(@PathVariable Long id) {
        List<QuestionRelation> relations = questionRelationMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<QuestionRelation>()
                        .eq(QuestionRelation::getQuestionId, id));
        List<Long> relatedIds = relations.stream()
                .map(QuestionRelation::getRelatedQuestionId)
                .collect(Collectors.toList());
        if (relatedIds.isEmpty()) {
            return Result.success(List.of());
        }
        List<Question> questions = questionService.listByIds(relatedIds);
        List<QuestionVO> vos = questions.stream()
                .map(this::toVO)
                .collect(Collectors.toList());
        return Result.success(vos);
    }

    private QuestionVO toVO(Question q) {
        QuestionVO vo = new QuestionVO();
        BeanUtils.copyProperties(q, vo);
        return vo;
    }
}
