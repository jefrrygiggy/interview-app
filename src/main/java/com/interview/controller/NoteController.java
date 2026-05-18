package com.interview.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.interview.common.Result;
import com.interview.dto.DebriefDTO;
import com.interview.dto.NoteCreateDTO;
import com.interview.dto.NoteVO;
import com.interview.entity.InterviewNote;
import com.interview.service.NoteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/note")
@RequiredArgsConstructor
public class NoteController {

    private final NoteService noteService;

    @PostMapping
    public Result<NoteVO> create(@Valid @RequestBody NoteCreateDTO dto) {
        InterviewNote note = noteService.create(dto);
        return Result.success(toVO(note));
    }

    @PutMapping("/{id}")
    public Result<NoteVO> update(@PathVariable Long id, @Valid @RequestBody NoteCreateDTO dto) {
        InterviewNote note = noteService.update(id, dto);
        return Result.success(toVO(note));
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        noteService.softDelete(id);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String company,
            @RequestParam(required = false) String result) {
        Page<InterviewNote> pageResult = noteService.listByPage(page, size, company, result);
        return Result.success(Map.of(
                "total", pageResult.getTotal(),
                "pages", pageResult.getPages(),
                "current", pageResult.getCurrent(),
                "records", pageResult.getRecords().stream().map(this::toVO).collect(Collectors.toList())));
    }

    @GetMapping("/{id}")
    public Result<NoteVO> detail(@PathVariable Long id) {
        InterviewNote note = noteService.getById(id);
        if (note == null) {
            return Result.fail(404, "面经不存在");
        }
        return Result.success(toVO(note));
    }

    @PostMapping("/{id}/debrief")
    public Result<?> debrief(@PathVariable Long id, @Valid @RequestBody DebriefDTO dto) {
        noteService.debrief(id, dto);
        return Result.success();
    }

    @GetMapping(value = "/{id}/report", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter report(@PathVariable Long id) {
        SseEmitter emitter = new SseEmitter(180_000L);
        noteService.generateReport(id, emitter);
        return emitter;
    }

    @PostMapping(value = "/ai-answer", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter aiAnswer(@RequestBody Map<String, String> body) {
        String question = body.get("question");
        if (question == null || question.isBlank()) {
            SseEmitter emitter = new SseEmitter();
            emitter.completeWithError(new IllegalArgumentException("问题不能为空"));
            return emitter;
        }
        SseEmitter emitter = new SseEmitter(180_000L);
        noteService.generateAiAnswer(question, emitter);
        return emitter;
    }

    private NoteVO toVO(InterviewNote n) {
        NoteVO vo = new NoteVO();
        BeanUtils.copyProperties(n, vo);
        return vo;
    }
}
