package com.interview.service;

import com.interview.dto.ChatSessionCreateDTO;
import com.interview.entity.ChatMessage;
import com.interview.entity.ChatSession;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;

public interface ChatService {

    ChatSession createSession(ChatSessionCreateDTO dto);

    void askAsync(Long sessionId, String message, SseEmitter emitter);

    List<ChatMessage> getHistory(Long sessionId);

    Map<String, Object> markUnknown(Long sessionId, String questionText);
}
