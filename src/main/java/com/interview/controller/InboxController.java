package com.interview.controller;

import com.interview.common.Result;
import com.interview.dto.InboxCaptureDTO;
import com.interview.dto.InboxConvertDTO;
import com.interview.dto.InboxVO;
import com.interview.entity.Inbox;
import com.interview.service.InboxService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/inbox")
@RequiredArgsConstructor
public class InboxController {

    private final InboxService inboxService;

    @PostMapping
    public Result<InboxVO> capture(@Valid @RequestBody InboxCaptureDTO dto) {
        Inbox inbox = inboxService.capture(dto.getContent(), dto.getSourceTask());
        return Result.success(toVO(inbox));
    }

    @GetMapping("/list")
    public Result<List<InboxVO>> list() {
        List<Inbox> list = inboxService.listPending();
        List<InboxVO> vos = list.stream().map(this::toVO).collect(Collectors.toList());
        return Result.success(vos);
    }

    @PostMapping("/{id}/convert")
    public Result<Map<String, Object>> convert(@PathVariable Long id, @Valid @RequestBody InboxConvertDTO dto) {
        return Result.success(inboxService.convert(id, dto.getConvertTo()));
    }

    @DeleteMapping("/{id}")
    public Result<?> dismiss(@PathVariable Long id) {
        inboxService.dismiss(id);
        return Result.success();
    }

    private InboxVO toVO(Inbox i) {
        InboxVO vo = new InboxVO();
        BeanUtils.copyProperties(i, vo);
        return vo;
    }
}
