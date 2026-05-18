# STEPS.md — 每步详细实现说明

每次只执行一个 Step，实现前先输出计划，等确认后再动手。

---

## Step 1 — Spring Boot 骨架

**目标：** 项目能启动，基础框架搭好。

**要创建的文件：**

```
backend/
├── pom.xml                                          ← 依赖配置
├── src/main/resources/
│   └── application.yml                              ← 配置文件
└── src/main/java/com/interview/
    ├── InterviewApplication.java                    ← 启动类
    ├── common/
    │   ├── Result.java                              ← 统一返回结构
    │   ├── ResultCode.java                          ← 状态码枚举
    │   └── GlobalExceptionHandler.java              ← 全局异常处理
    └── config/
        ├── RedisConfig.java                         ← Redis 序列化配置
        └── AiConfig.java                            ← Spring AI 配置
```

**Result.java 必须包含：**
```java
public class Result<T> {
    private Integer code;
    private String message;
    private T data;
    public static <T> Result<T> success(T data) {...}
    public static Result<?> fail(Integer code, String message) {...}
}
```

**application.yml 模板（所有密钥用环境变量）：**
```yaml
server:
  port: 8080
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/interview_app?useSSL=false&serverTimezone=Asia/Shanghai
    username: ${DB_USERNAME:root}
    password: ${DB_PASSWORD}
    driver-class-name: com.mysql.cj.jdbc.Driver
  data:
    redis:
      host: ${REDIS_HOST:localhost}
      port: 6379
      password: ${REDIS_PASSWORD:}
  ai:
    openai:
      api-key: ${DASHSCOPE_API_KEY}
      base-url: https://dashscope.aliyuncs.com/compatible-mode
      chat:
        options:
          model: qwen-turbo
mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true
  global-config:
    db-config:
      logic-delete-field: isDeleted
      logic-delete-value: 1
      logic-not-delete-value: 0
```

**验收：** `mvn spring-boot:run` 启动无报错，访问 `http://localhost:8080/actuator/health` 返回 UP。

---

## Step 2 — 数据库建表

**目标：** 所有表创建完毕，Entity 和 Mapper 生成。

**操作：**
1. 在 `src/main/resources/` 下创建 `schema.sql`，内容参考 SCHEMA.md
2. 在 MySQL 中执行 schema.sql
3. 为每张表生成对应的 Entity 类（`src/main/java/com/interview/entity/`）
4. 为每张表生成对应的 Mapper 接口（`src/main/java/com/interview/mapper/`），继承 `BaseMapper<T>`

**Entity 规范：**
```java
@Data
@TableName("tb_question")
public class Question {
    @TableId(type = IdType.AUTO)
    private Long id;
    // ... 其他字段
    @TableLogic
    private Integer isDeleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

**验收：** 写一个临时测试，查询 tb_question 表返回空列表，无报错。

---

## Step 3 — 题目模块 + 遗忘曲线

**目标：** 题目 CRUD 接口全部可用，遗忘曲线调度逻辑正确。

**要创建的文件：**
```
controller/QuestionController.java
service/QuestionService.java
service/impl/QuestionServiceImpl.java
service/ReviewScheduleService.java
service/impl/ReviewScheduleServiceImpl.java
dto/QuestionCreateDTO.java
dto/QuestionUpdateDTO.java
dto/QuestionVO.java
```

**ReviewScheduleService 必须包含的方法：**
```java
// 为题目创建复习计划（新增题目或标记不会时调用）
void createSchedule(Long questionId);

// 标记复习完成，更新下次复习时间
void markDone(Long questionId);

// 跳过，顺延1天
void skip(Long questionId);

// 答错，重置复习进度
void resetProgress(Long questionId);

// 查询今日待复习题目列表
List<Question> findTodayDue();
```

**遗忘曲线间隔常量（必须在 ReviewScheduleService 里定义）：**
```java
private static final int[] REVIEW_INTERVALS = {1, 2, 4, 7, 15};
```

**markDone 逻辑：**
```
review_count = 当前 review_count + 1
if review_count >= 5:
    tb_review_schedule.status = DONE
    tb_question.status = MASTERED
else:
    next_review_date = LocalDate.now() + REVIEW_INTERVALS[review_count]
```

**验收 curl：**
```bash
# 新增题目
curl -X POST http://localhost:8080/api/question \
  -H "Content-Type: application/json" \
  -d '{"questionText":"AQS的原理是什么","tags":["并发","JVM"]}'

# 查询今日待复习（此时应为空）
curl http://localhost:8080/api/review/today
```

---

## Step 4 — AI 问答 + 标记不会

**目标：** SSE 流式问答可用，标记不会完整流程正确。

**要创建的文件：**
```
controller/ChatController.java
service/ChatService.java
service/impl/ChatServiceImpl.java
dto/AskRequestDTO.java
dto/MarkUnknownRequestDTO.java
```

**ChatController 的 SSE 接口写法：**
```java
@PostMapping(value = "/api/chat/ask", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
public SseEmitter ask(@RequestBody AskRequestDTO dto) {
    SseEmitter emitter = new SseEmitter(180_000L); // 3分钟超时
    chatService.askAsync(dto, emitter);
    return emitter;
}
```

**ChatServiceImpl.askAsync 逻辑：**
```
1. 查 tb_chat_message where session_id=? 取最近10条，按时间正序
2. 如果 session 有关联 question_id，取 question_text 拼入 system prompt
3. 把消息列表组装成 Spring AI 的 messages
4. 调用大模型，流式返回
5. 每收到一段文字，通过 emitter.send() 推给客户端
6. 同时把完整回复存入 tb_chat_message（role=assistant）
7. 流结束发送 emitter.send("[DONE]")，然后 emitter.complete()
```

**markUnknown 逻辑（严格按顺序）：**
```
1. 查 tb_chat_message where session_id=? and role='user' order by created_at desc limit 1
   → 取 content 作为 question_text
2. 查 tb_chat_message where session_id=? and role='assistant'
   → 所有 content 拼接作为 ai_answer
3. INSERT tb_question(question_text, ai_answer, status='UNKNOWN', source='AI_CHAT')
4. UPDATE tb_chat_session SET question_id=新id WHERE id=sessionId
5. 调用 ReviewScheduleService.createSchedule(新questionId)
6. 返回 Result.success(Map.of("questionId", 新id, "message", "已加入复习队列"))
```

**验收：**
```bash
# 创建会话
curl -X POST http://localhost:8080/api/chat/session \
  -H "Content-Type: application/json" \
  -d '{"sessionType":"FREE"}'

# 发起问答（SSE，需要支持流式的工具，如 httpie）
http --stream POST http://localhost:8080/api/chat/ask \
  sessionId=1 message="AQS的原理是什么"

# 标记不会（验证 tb_question 和 tb_review_schedule 是否正确创建）
curl -X POST http://localhost:8080/api/chat/mark-unknown \
  -H "Content-Type: application/json" \
  -d '{"sessionId":1}'
```

---

## Step 5 — 复习模块

**目标：** 今日待复习列表、完成、跳过接口可用。

**要创建的文件：**
```
controller/ReviewController.java
```

复用 Step 3 中已实现的 `ReviewScheduleService`，Controller 只做参数校验和调用。

**验收：**
```bash
# 查今日待复习
curl http://localhost:8080/api/review/today

# 标记完成（用上一步创建的题目id）
curl -X POST http://localhost:8080/api/review/1/done

# 验证 tb_review_schedule 的 next_review_date 已更新
```

---

## Step 6 — 每日简报

**目标：** 定时任务每天 08:00 生成简报，/api/stats/brief 返回正确数据。

**要创建的文件：**
```
job/DailyBriefJob.java
controller/StatsController.java
service/StatsService.java
service/impl/StatsServiceImpl.java
dto/BriefVO.java
```

**DailyBriefJob 逻辑：**
```
@Scheduled(cron = "0 0 8 * * ?")
1. 查今日到期复习题数量（next_review_date = today）
2. 查 tb_interview_note 最近一条，计算 interview_date 距今天数
3. 查昨日新增 status=UNKNOWN 的题目数量
4. 查最近7天 tb_daily_log（专注时长、复习完成率）
5. 组装 Prompt，调大模型生成"今日学习路径建议"文案
6. INSERT 或 UPDATE tb_daily_log（log_date=today）
```

**验收：**
```bash
# 手动触发（临时加一个测试接口调用 job）
curl http://localhost:8080/api/stats/brief
# 返回 todayReviewCount、daysUntilInterview、aiSuggestedPath
```

---

## Step 7 — 面经模块

**目标：** 面经 CRUD、复盘表单、AI 复盘报告可用。

**要创建的文件：**
```
controller/NoteController.java
service/NoteService.java
service/impl/NoteServiceImpl.java
dto/NoteCreateDTO.java
dto/DebriefDTO.java
```

**debrief 接口逻辑：**
```
遍历 masteredQuestionIds → questionService.updateStatus(id, MASTERED)
遍历 unknownQuestionIds  → questionService.updateStatus(id, UNKNOWN)
                         → reviewScheduleService.createSchedule(id)
遍历 watchQuestionIds    → questionService.updateStatus(id, LEARNING)
```

**AI 复盘报告（SSE）Prompt 模板：**
```
你是一位面试辅导老师。以下是一次面试的复盘信息：
公司：{company}，岗位：{position}，结果：{result}
答得好的题：{masteredList}
答得差的题：{unknownList}
请分析这次面试的薄弱方向，并给出下一步准备建议。
```

---

## Step 8 — 专注模块

**目标：** 专注开始/中断/结束、稍后队列、番茄钟记录可用。

**要创建的文件：**
```
controller/FocusController.java
controller/InboxController.java
service/FocusService.java
service/impl/FocusServiceImpl.java
service/InboxService.java
service/impl/InboxServiceImpl.java
```

**focusEnd 逻辑：**
```
1. 更新 tb_focus_session（end_time=now, status=COMPLETED, duration_minutes=计算值）
2. 查今天 tb_daily_log，不存在则创建
3. 累加 focus_minutes、pomodoro_count
4. 查今天 tb_focus_interrupt where session_id=? 的数量，累加 interrupt_count
```

**inboxConvert 逻辑（convertTo=QUESTION 时）：**
```
1. 用 inbox.content 作为 question_text 创建题目（status=UNKNOWN）
2. reviewScheduleService.createSchedule(新questionId)
3. 更新 tb_inbox（status=CONVERTED, converted_to=QUESTION, converted_id=新questionId）
```

---

## Step 9 — 模拟面试模块

**目标：** 开始面试、提交回答（SSE评分）、结束生成报告可用。

**要创建的文件：**
```
controller/MockController.java
service/MockService.java
service/impl/MockServiceImpl.java
dto/MockStartDTO.java
dto/MockAnswerDTO.java
```

**mockStart 逻辑：**
```
1. 根据 scope/tags/statusFilter 查题目列表，随机取 questionCount 道
2. 创建 tb_chat_session（session_type=MOCK_INTERVIEW）
3. 取第一道题返回给客户端
```

**mockAnswer SSE Prompt 模板：**
```
你是一位严格的 Java 技术面试官。
题目：{questionText}
候选人的回答：{answer}

请：
1. 给这个回答打分（1-10分）
2. 指出回答中的漏洞或不准确的地方
3. 如果有必要，提出一个追问
格式：评分：X分\n漏洞：...\n追问：...
```

**答错判断：** AI 回复中提取评分，若 < 6 分，调用 `reviewScheduleService.resetProgress(questionId)`

---

## Step 10 — Android 客户端

**目标：** 核心页面可用，能和后端正常通信。

**实现顺序：**
```
① 网络层（ApiClient + Retrofit + SSE EventSource）
② 首页（今日简报卡片 + 待复习列表）
③ 题目列表页（分Tab + 搜索）
④ AI 问答页（流式渲染 + 标记不会按钮）
⑤ 复习页（复习题目 + 完成/跳过）
⑥ 专注模式（状态条 + 切换拦截 + 番茄钟）
⑦ 面经列表页 + 详情页
⑧ 稍后队列页
```

每实现完一个页面停下来，等确认后再做下一个。

**SSE 接收必须用 OkHttp EventSource（见 CLAUDE.md）**

---

## Step 11 — 统计模块

**目标：** 历史日志、趋势数据接口可用，Android 统计页展示图表。

**后端新增接口：**
```
GET /api/stats/history   最近30天的 tb_daily_log 列表
GET /api/stats/trend     各标签题目掌握率（MASTERED/总数）
GET /api/stats/mock-scores  模拟面试历史得分趋势
GET /api/focus/weekly-report  本周中断分析（AI生成）
```

**Android 图表库：** 使用 MPAndroidChart，在 build.gradle 中添加：
```gradle
implementation 'com.github.PhilJay:MPAndroidChart:v3.1.0'
```
