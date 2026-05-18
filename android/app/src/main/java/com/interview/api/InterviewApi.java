package com.interview.api;

import com.interview.model.*;
import retrofit2.Call;
import retrofit2.http.*;

import java.util.List;
import java.util.Map;

public interface InterviewApi {

    // ===== 题目 =====
    @POST("/api/question")
    Call<Result<Question>> createQuestion(@Body Map<String, Object> body);

    @PUT("/api/question/{id}")
    Call<Result<Question>> updateQuestion(@Path("id") long id, @Body Map<String, Object> body);

    @DELETE("/api/question/{id}")
    Call<Result<Void>> deleteQuestion(@Path("id") long id);

    @GET("/api/question/list")
    Call<Result<Map<String, Object>>> questionList(@QueryMap Map<String, Object> params);

    @GET("/api/question/{id}")
    Call<Result<Question>> questionDetail(@Path("id") long id);

    @PUT("/api/question/{id}/status")
    Call<Result<Void>> updateQuestionStatus(@Path("id") long id, @Body Map<String, Object> body);

    @GET("/api/question/{id}/related")
    Call<Result<List<Question>>> questionRelated(@Path("id") long id);

    // ===== 复习 =====
    @GET("/api/review/today")
    Call<Result<List<Question>>> reviewToday();

    @POST("/api/review/{questionId}/done")
    Call<Result<Void>> reviewDone(@Path("questionId") long questionId);

    @POST("/api/review/{questionId}/skip")
    Call<Result<Void>> reviewSkip(@Path("questionId") long questionId);

    @GET("/api/review/schedule")
    Call<Result<List<ReviewSchedule>>> reviewSchedule();

    // ===== AI 问答 =====
    @POST("/api/chat/session")
    Call<Result<ChatSession>> createSession(@Body Map<String, Object> body);

    @GET("/api/chat/history/{sessionId}")
    Call<Result<List<ChatMessage>>> chatHistory(@Path("sessionId") long sessionId);

    @POST("/api/chat/mark-unknown")
    Call<Result<Map<String, Object>>> markUnknown(@Body Map<String, Object> body);

    // ===== 面经 =====
    @POST("/api/note")
    Call<Result<InterviewNote>> noteCreate(@Body Map<String, Object> body);

    @PUT("/api/note/{id}")
    Call<Result<InterviewNote>> noteUpdate(@Path("id") long id, @Body Map<String, Object> body);

    @DELETE("/api/note/{id}")
    Call<Result<Void>> noteDelete(@Path("id") long id);

    @GET("/api/note/list")
    Call<Result<Map<String, Object>>> noteList(@QueryMap Map<String, Object> params);

    @GET("/api/note/{id}")
    Call<Result<InterviewNote>> noteDetail(@Path("id") long id);

    @POST("/api/note/{id}/debrief")
    Call<Result<Void>> noteDebrief(@Path("id") long id, @Body Map<String, Object> body);

    // ===== 统计 =====
    @GET("/api/stats/brief")
    Call<Result<BriefVO>> statsBrief();

    @GET("/api/stats/daily")
    Call<Result<DailyLog>> statsDaily();

    @GET("/api/stats/history")
    Call<Result<List<DailyLog>>> statsHistory();

    @GET("/api/stats/trend")
    Call<Result<List<Map<String, Object>>>> statsTrend();

    @GET("/api/stats/mock-scores")
    Call<Result<List<Map<String, Object>>>> statsMockScores();

    // ===== 模拟面试 =====
    @POST("/api/mock/start")
    Call<Result<Map<String, Object>>> mockStart(@Body Map<String, Object> body);

    @POST("/api/mock/finish")
    Call<Result<String>> mockFinish(@Body Map<String, Object> body);

    @GET("/api/mock/report/{sessionId}")
    Call<Result<String>> mockReport(@Path("sessionId") long sessionId);

    // ===== 专注 =====
    @POST("/api/focus/start")
    Call<Result<FocusSession>> focusStart(@Body Map<String, Object> body);

    @POST("/api/focus/interrupt")
    Call<Result<Void>> focusInterrupt(@Body Map<String, Object> body);

    @POST("/api/focus/end")
    Call<Result<Void>> focusEnd(@Body Map<String, Object> body);

    @GET("/api/focus/weekly-report")
    Call<Result<String>> focusWeeklyReport();

    // ===== 稍后队列 =====
    @POST("/api/inbox")
    Call<Result<Inbox>> inboxCapture(@Body Map<String, Object> body);

    @GET("/api/inbox/list")
    Call<Result<List<Inbox>>> inboxList();

    @POST("/api/inbox/{id}/convert")
    Call<Result<Map<String, Object>>> inboxConvert(@Path("id") long id, @Body Map<String, Object> body);

    @DELETE("/api/inbox/{id}")
    Call<Result<Void>> inboxDismiss(@Path("id") long id);

    // ===== 提醒 =====
    @POST("/api/reminder")
    Call<Result<Map<String, Object>>> reminderCreate(@Body Map<String, Object> body);

    @PUT("/api/reminder/{id}")
    Call<Result<Map<String, Object>>> reminderUpdate(@Path("id") long id, @Body Map<String, Object> body);

    @DELETE("/api/reminder/{id}")
    Call<Result<Void>> reminderDelete(@Path("id") long id);

    @GET("/api/reminder/list")
    Call<Result<List<Map<String, Object>>>> reminderList();

    @PUT("/api/reminder/{id}/toggle")
    Call<Result<Void>> reminderToggle(@Path("id") long id);
}
