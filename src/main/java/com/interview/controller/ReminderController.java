package com.interview.controller;

import com.interview.common.Result;
import com.interview.dto.ReminderCreateDTO;
import com.interview.dto.ReminderUpdateDTO;
import com.interview.dto.ReminderVO;
import com.interview.entity.Reminder;
import com.interview.service.ReminderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reminder")
@RequiredArgsConstructor
public class ReminderController {

    private final ReminderService reminderService;

    @PostMapping
    public Result<ReminderVO> create(@Valid @RequestBody ReminderCreateDTO dto) {
        Reminder reminder = reminderService.create(dto);
        return Result.success(toVO(reminder));
    }

    @PutMapping("/{id}")
    public Result<ReminderVO> update(@PathVariable Long id, @Valid @RequestBody ReminderUpdateDTO dto) {
        Reminder reminder = reminderService.update(id, dto);
        return Result.success(toVO(reminder));
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        reminderService.softDelete(id);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<List<ReminderVO>> list() {
        List<Reminder> list = reminderService.listAll();
        List<ReminderVO> vos = list.stream().map(this::toVO).collect(Collectors.toList());
        return Result.success(vos);
    }

    @PutMapping("/{id}/toggle")
    public Result<?> toggle(@PathVariable Long id) {
        reminderService.toggle(id);
        return Result.success();
    }

    private ReminderVO toVO(Reminder r) {
        ReminderVO vo = new ReminderVO();
        BeanUtils.copyProperties(r, vo);
        return vo;
    }
}
