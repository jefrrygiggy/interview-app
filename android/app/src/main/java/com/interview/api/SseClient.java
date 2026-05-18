package com.interview.api;

import com.google.gson.Gson;
import okhttp3.*;
import okhttp3.sse.EventSource;
import okhttp3.sse.EventSourceListener;
import okhttp3.sse.EventSources;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class SseClient {

    private static final Gson GSON = new Gson();
    private static String getBaseUrl() {
        String url = ServerConfig.SERVER_URL;
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
    private static OkHttpClient sseClient;

    public static OkHttpClient getSseClient() {
        if (sseClient == null) {
            sseClient = new OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(0, TimeUnit.MILLISECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .build();
        }
        return sseClient;
    }

    /** AI 问答 SSE */
    public static EventSource askStream(long sessionId, String message, EventSourceListener listener) {
        Map<String, Object> bodyMap = new HashMap<>();
        bodyMap.put("sessionId", sessionId);
        bodyMap.put("message", message);
        String json = GSON.toJson(bodyMap);
        RequestBody body = RequestBody.create(json, MediaType.parse("application/json"));
        Request request = new Request.Builder()
                .url(getBaseUrl() + "/api/chat/ask")
                .post(body)
                .header("Accept", "text/event-stream")
                .build();
        return EventSources.createFactory(getSseClient()).newEventSource(request, listener);
    }

    /** AI 评分 SSE */
    public static EventSource mockAnswerStream(long sessionId, long questionId, String answer, EventSourceListener listener) {
        Map<String, Object> bodyMap = new HashMap<>();
        bodyMap.put("sessionId", sessionId);
        bodyMap.put("questionId", questionId);
        bodyMap.put("answer", answer);
        String json = GSON.toJson(bodyMap);
        RequestBody body = RequestBody.create(json, MediaType.parse("application/json"));
        Request request = new Request.Builder()
                .url(getBaseUrl() + "/api/mock/answer")
                .post(body)
                .header("Accept", "text/event-stream")
                .build();
        return EventSources.createFactory(getSseClient()).newEventSource(request, listener);
    }

    /** 面经复盘报告 SSE */
    public static EventSource noteReportStream(long noteId, EventSourceListener listener) {
        Request request = new Request.Builder()
                .url(getBaseUrl() + "/api/note/" + noteId + "/report")
                .get()
                .header("Accept", "text/event-stream")
                .build();
        return EventSources.createFactory(getSseClient()).newEventSource(request, listener);
    }

    /** 面经 AI 解答 SSE */
    public static EventSource noteAiAnswerStream(String question, EventSourceListener listener) {
        Map<String, Object> bodyMap = new HashMap<>();
        bodyMap.put("question", question);
        String json = GSON.toJson(bodyMap);
        RequestBody body = RequestBody.create(json, MediaType.parse("application/json"));
        Request request = new Request.Builder()
                .url(getBaseUrl() + "/api/note/ai-answer")
                .post(body)
                .header("Accept", "text/event-stream")
                .build();
        return EventSources.createFactory(getSseClient()).newEventSource(request, listener);
    }
}
