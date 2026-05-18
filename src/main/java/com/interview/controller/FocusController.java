package com.interview.controller;

import com.interview.common.Result;
import com.interview.dto.FocusEndDTO;
import com.interview.dto.FocusInterruptDTO;
import com.interview.dto.FocusSessionVO;
import com.interview.dto.FocusStartDTO;
import com.interview.entity.FocusSession;
import com.interview.service.FocusService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/focus")
@RequiredArgsConstructor
public class FocusController {

    private final FocusService focusService;

    @PostMapping("/start")
    public Result<FocusSessionVO> start(@Valid @RequestBody FocusStartDTO dto) {
        FocusSession session = focusService.start(dto.getTaskType(), dto.getTaskDesc());
        return Result.success(toVO(session));
    }

    @PostMapping("/interrupt")
    public Result<?> interrupt(@Valid @RequestBody FocusInterruptDTO dto) {
        focusService.interrupt(dto.getSessionId(), dto.getFromTask(), dto.getToTask(), dto.getReason());
        return Result.success();
    }

    @PostMapping("/end")
    public Result<?> end(@Valid @RequestBody FocusEndDTO dto) {
        focusService.end(dto.getSessionId(), dto.getPomodoroCount() != null ? dto.getPomodoroCount() : 0);
        return Result.success();
    }

    @GetMapping("/weekly-report")
    public Result<String> weeklyReport() {
        return Result.success(focusService.weeklyReport());
    }

    private FocusSessionVO toVO(FocusSession s) {
        FocusSessionVO vo = new FocusSessionVO();
        BeanUtils.copyProperties(s, vo);
        return vo;
    }
}
