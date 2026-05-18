package com.interview.controller;

import com.interview.common.Result;
import com.interview.dto.AskRequestDTO;
import com.interview.dto.ChatMessageVO;
import com.interview.dto.ChatSessionCreateDTO;
import com.interview.dto.ChatSessionVO;
import com.interview.dto.MarkUnknownRequestDTO;
import com.interview.entity.ChatMessage;
import com.interview.entity.ChatSession;
import com.interview.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping("/session")
    public Result<ChatSessionVO> createSession(@Valid @RequestBody ChatSessionCreateDTO dto) {
        ChatSession session = chatService.createSession(dto);
        return Result.success(toSessionVO(session));
    }

    @PostMapping(value = "/ask", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter ask(@Valid @RequestBody AskRequestDTO dto) {
        SseEmitter emitter = new SseEmitter(180_000L);
        chatService.askAsync(dto.getSessionId(), dto.getMessage(), emitter);
        return emitter;
    }

    @GetMapping("/history/{sessionId}")
    public Result<List<ChatMessageVO>> history(@PathVariable Long sessionId) {
        List<ChatMessage> messages = chatService.getHistory(sessionId);
        List<ChatMessageVO> vos = messages.stream().map(this::toMessageVO).collect(Collectors.toList());
        return Result.success(vos);
    }

    @PostMapping("/mark-unknown")
    public Result<Map<String, Object>> markUnknown(@Valid @RequestBody MarkUnknownRequestDTO dto) {
        Map<String, Object> result = chatService.markUnknown(dto.getSessionId(), dto.getQuestionText());
        return Result.success(result);
    }

    private ChatSessionVO toSessionVO(ChatSession s) {
        ChatSessionVO vo = new ChatSessionVO();
        BeanUtils.copyProperties(s, vo);
        return vo;
    }

    private ChatMessageVO toMessageVO(ChatMessage m) {
        ChatMessageVO vo = new ChatMessageVO();
        BeanUtils.copyProperties(m, vo);
        return vo;
    }
}
