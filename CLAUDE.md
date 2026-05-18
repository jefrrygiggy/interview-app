# 面试备战 App — CLAUDE.md

## 项目概述
面向 Java 后端开发者的面试备战工具，核心功能：题库管理、AI 问答、遗忘曲线复习、模拟面试、专注锁定。
后端提供 REST API，Android 客户端消费接口。

---

## 目录结构

```
interview-app/
├── CLAUDE.md
├── backend/                  # Spring Boot 后端
│   ├── src/main/java/com/interview/
│   │   ├── common/           # 统一返回、异常、工具类
│   │   ├── config/           # Spring 配置类
│   │   ├── controller/       # Controller 层
│   │   ├── service/          # Service 接口
│   │   │   └── impl/         # Service 实现
│   │   ├── mapper/           # MyBatis-Plus Mapper
│   │   ├── entity/           # 数据库实体
│   │   ├── dto/              # 请求/响应 DTO
│   │   └── job/              # 定时任务
│   └── src/main/resources/
│       ├── application.yml
│       └── schema.sql
└── android/                  # Android 客户端
    └── app/src/main/java/com/interview/
        ├── api/              # Retrofit 接口定义
        ├── model/            # 数据模型
        ├── ui/               # Activity / Fragment
        ├── viewmodel/        # ViewModel
        └── util/             # 工具类
```

---

## 后端规范

### 基本信息
- Spring Boot 3.x，端口 8080
- 数据库：MySQL 8，库名 `interview_app`
- 缓存：Redis，存 AI 对话上下文（key: `chat:session:{sessionId}`）
- AI：Spring AI + 通义千问，OpenAI 兼容协议

### 依赖清单
```xml
spring-boot-starter-web
spring-boot-starter-data-redis
mybatis-plus-boot-starter
mysql-connector-j
spring-ai-openai-spring-boot-starter
lombok
spring-boot-starter-actuator
```

### 统一返回结构
所有接口必须使用 `Result<T>`，位于 `com.interview.common.Result`：
```java
// 成功
Result.success(data)
// 失败
Result.fail(code, message)
// 常用状态码：200成功 400参数错误 404不存在 500服务器错误
```

### 全局异常处理
`com.interview.common.GlobalExceptionHandler`，捕获所有未处理异常，统一返回 Result.fail。

### 安全规则（必须遵守）
- **绝对禁止** API Key、数据库密码硬编码在任何文件里
- 所有密钥从环境变量读取：
  ```yaml
  # application.yml 写法
  spring:
    datasource:
      password: ${DB_PASSWORD}
    ai:
      openai:
        api-key: ${DASHSCOPE_API_KEY}
  redis:
    password: ${REDIS_PASSWORD:}   # 本地无密码时留空
  ```
- `.gitignore` 必须包含 `.env` 和 `application-local.yml`

### 数据库操作规范
- 统一用 MyBatis-Plus，简单 CRUD 不手写 SQL
- 复杂查询（多表 join、统计）用 `@Select` 注解或 XML
- 每张表必须有 `id`（BIGINT AUTO_INCREMENT）和 `created_at`
- 软删除用 `@TableLogic`，不物理删除

### AI 对话上下文管理
每次调用大模型，只传最近 **10 条消息** + 题目原文（如有），防止 token 无限增长：
```java
// 取最近10条
List<ChatMessage> recent = messages.stream()
    .sorted(Comparator.comparing(ChatMessage::getCreatedAt).reversed())
    .limit(10)
    .collect(Collectors.toList());
Collections.reverse(recent);
```

### SSE 流式输出
- 使用 `SseEmitter`，超时设置 3 分钟
- Controller 返回 `SseEmitter`，不是 `Result<>`
- 流结束后发送 `[DONE]` 事件，前端据此判断结束

---

## 遗忘曲线核心规则

```
复习间隔（天）：  第1次→1天  第2次→2天  第3次→4天  第4次→7天  第5次→15天
第5次完成后：    状态自动升为 MASTERED，停止调度
跳过（SKIP）：   不重置间隔，next_review_date 顺延1天
答错 / 模拟面试不通过：重置 review_count=0，明天重新开始
```

对应 Java 常量：
```java
public static final int[] REVIEW_INTERVALS = {1, 2, 4, 7, 15};
```

---

## 标记不会的完整流程

用户在 AI 问答页点"标记不会"时，后端执行：
1. 取当前 session 最后一条 `role=user` 的消息作为题干
2. 取当前 session 所有 `role=assistant` 的消息拼接为 `ai_answer`
3. 创建 `tb_question`（status=UNKNOWN, source=AI_CHAT）
4. 将 `tb_chat_session.question_id` 更新为新题目 id
5. 创建 `tb_review_schedule`（review_count=0, next_review_date=明天）
6. 返回新题目 id 和"已加入复习队列"提示

---

## 每日简报生成规则

每天 08:00 由 `@Scheduled` 触发：
1. 查 `next_review_date = today` 的题目数量
2. 查最近一条面经的 `interview_date`，计算距今天数
3. 查昨日新增 `status=UNKNOWN` 的题目数量
4. 查最近 7 天答题历史（模拟面试得分 + 复习完成率）
5. 组装 Prompt → 调大模型 → 生成今日学习路径建议
6. 存入 `tb_daily_log.ai_comment`
7. 触发 Android 本地推送通知（通过接口通知客户端拉取）

---

## Android 规范

### 基本信息
- Java（不用 Kotlin）
- minSdk 26，targetSdk 34
- 后端地址：开发环境 `http://10.0.2.2:8080`（模拟器访问本机）
- 网络库：Retrofit2 + OkHttp

### SSE 接收方式
**必须用 OkHttp 的 `EventSource`，不能用普通 `Call`：**
```java
OkHttpClient client = new OkHttpClient.Builder()
    .readTimeout(0, TimeUnit.MILLISECONDS)  // SSE 必须设为0，否则超时断开
    .build();

Request request = new Request.Builder()
    .url(BASE_URL + "/api/chat/ask")
    .post(body)
    .build();

EventSource eventSource = EventSources.createFactory(client)
    .newEventSource(request, new EventSourceListener() {
        @Override
        public void onEvent(EventSource es, String id, String type, String data) {
            if ("[DONE]".equals(data)) {
                // 流结束
                return;
            }
            // 更新 UI（需切换到主线程）
            runOnUiThread(() -> appendText(data));
        }
    });
```

### WorkManager 保活（国内设备必须处理）
```java
// 使用 setRequiresBatteryNotLow + 前台服务方式
OneTimeWorkRequest reminderWork = new OneTimeWorkRequest.Builder(ReminderWorker.class)
    .setConstraints(new Constraints.Builder()
        .setRequiresBatteryNotLow(false)
        .build())
    .build();

// 同时在 AndroidManifest.xml 加入前台服务权限
// <uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
```

### ViewModel 规范
每个页面对应一个 ViewModel，网络请求在 ViewModel 里发，用 `LiveData` 通知 UI，禁止在 Activity 里直接调接口。

---

## Claude Code 行为规则

- 每个 Step 实现前必须先输出计划，等确认后再动手
- 每实现一个小功能点就停下来，不要一口气实现整个模块
- 遇到需求不清晰的地方，先问我，不要自己假设
- 不要修改我没有提到的文件
- 不要删除已有代码，除非我明确说"删除"
- 每次开发都必须严格按照 CLAUDE.md / SCHEMA.md / API.md / STEPS.md 文档内容来，不得偏离

---

## 开发顺序（严格按此执行）

```
Step 1   Spring Boot 骨架（依赖、配置、Result、GlobalExceptionHandler）
Step 2   数据库建表（执行 schema.sql，生成所有 Entity 和 Mapper）
Step 3   题目模块 CRUD + 遗忘曲线调度服务（ReviewScheduleService）
Step 4   AI 问答接口（SSE 流式 + 对话历史 + 标记不会完整流程）
Step 5   复习模块接口（今日待复习 + 完成 + 跳过）
Step 6   每日简报服务（定时任务 + AI 生成学习路径）
Step 7   面经模块 + 复盘报告
Step 8   专注模块（Focus Lock + 中断日志 + 稍后队列 + 番茄钟）
Step 9   模拟面试模块
Step 10  Android 客户端（网络层 → 首页 → 题目页 → AI问答页 → 复习页）
Step 11  统计模块
```

**每个 Step 完成后必须：**
1. 确认没有任何硬编码的密钥
2. 跑一次 curl 测试（后端）或手动点击测试（Android）
3. 确认通过后再进入下一个 Step

---

## 当前进度记录（每完成一个 Step 在这里打勾）

- [x] Step 1  Spring Boot 骨架
- [x] Step 2  数据库建表
- [x] Step 3  题目模块 + 遗忘曲线
- [x] Step 4  AI 问答 + 标记不会
- [x] Step 5  复习模块
- [x] Step 6  每日简报
- [x] Step 7  面经模块
- [x] Step 8  专注模块
- [x] Step 9  模拟面试
- [x] Step 10 Android 客户端（网络层 + 首页壳 + 统计页）
- [x] Step 11 统计模块
