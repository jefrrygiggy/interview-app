# API.md — 接口清单

所有接口统一返回 `Result<T>`，SSE 接口除外。

---

## 面经模块 `/api/note`

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/note` | 新增面经 |
| PUT | `/api/note/{id}` | 编辑面经 |
| DELETE | `/api/note/{id}` | 软删除面经 |
| GET | `/api/note/list` | 面经列表（分页） |
| GET | `/api/note/{id}` | 面经详情 |
| POST | `/api/note/{id}/debrief` | 提交复盘表单 |
| GET | `/api/note/{id}/report` | AI 复盘报告（SSE） |

**POST /api/note 请求体：**
```json
{
  "company": "字节跳动",
  "position": "Java后端",
  "interviewDate": "2025-08-15",
  "round": 2,
  "interviewerStyle": "偏八股",
  "difficulty": 4,
  "result": "PENDING",
  "content": "问了AQS、Redis..."
}
```

**POST /api/note/{id}/debrief 请求体：**
```json
{
  "masteredQuestionIds": [1, 2, 3],
  "unknownQuestionIds": [4, 5],
  "watchQuestionIds": [6]
}
```
业务规则：
- `masteredQuestionIds` → 题目状态设为 MASTERED
- `unknownQuestionIds` → 题目状态设为 UNKNOWN + 加入遗忘曲线队列
- `watchQuestionIds` → 题目状态设为 LEARNING

**GET /api/note/list 查询参数：**
```
company    公司名（模糊）
result     PASS/FAIL/PENDING
page       页码，默认1
size       每页数量，默认10
```

---

## 题目模块 `/api/question`

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/question` | 新增题目 |
| PUT | `/api/question/{id}` | 编辑题目 |
| DELETE | `/api/question/{id}` | 软删除题目 |
| GET | `/api/question/list` | 题目列表（分页） |
| GET | `/api/question/{id}` | 题目详情 |
| PUT | `/api/question/{id}/status` | 更新题目状态 |
| GET | `/api/question/{id}/related` | 关联题目列表 |

**GET /api/question/list 查询参数：**
```
status     UNKNOWN/LEARNING/MASTERED
tag        标签（如 Redis）
keyword    关键词（题干模糊搜索）
page       页码，默认1
size       每页数量，默认10
```

**PUT /api/question/{id}/status 请求体：**
```json
{ "status": "MASTERED" }
```

---

## 复习模块 `/api/review`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/review/today` | 今日待复习列表 |
| POST | `/api/review/{questionId}/done` | 标记复习完成 |
| POST | `/api/review/{questionId}/skip` | 跳过（顺延1天） |
| GET | `/api/review/schedule` | 全部复习计划 |

**POST /api/review/{questionId}/done 业务规则：**
```
review_count + 1
intervals = [1, 2, 4, 7, 15]
if review_count >= 5:
    tb_question.status = MASTERED
    tb_review_schedule.status = DONE（不再调度）
else:
    next_review_date = today + intervals[review_count]
    status = PENDING
```

**POST /api/review/{questionId}/skip 业务规则：**
```
next_review_date = today + 1
review_count 不变
status 保持 PENDING
```

---

## AI 问答模块 `/api/chat`

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/chat/session` | 创建新会话，返回 sessionId |
| POST | `/api/chat/ask` | 发起提问（SSE 流式） |
| GET | `/api/chat/history/{sessionId}` | 会话历史消息 |
| POST | `/api/chat/mark-unknown` | 标记不会 |

**POST /api/chat/session 请求体：**
```json
{
  "questionId": 1,
  "sessionType": "FREE"
}
```

**POST /api/chat/ask 请求体：**
```json
{
  "sessionId": 1,
  "message": "AQS 的核心原理是什么？"
}
```
返回：SSE 流，每帧是一段文字，最后一帧数据为 `[DONE]`

上下文规则：每次调用大模型只取该 session 最近 10 条消息 + 关联题目的 question_text（如有）

**POST /api/chat/mark-unknown 请求体：**
```json
{ "sessionId": 1 }
```
业务规则（严格按此顺序执行）：
1. 取 session 最后一条 role=user 的消息作为 question_text
2. 取 session 所有 role=assistant 的消息拼接为 ai_answer
3. 创建 tb_question（status=UNKNOWN, source=AI_CHAT）
4. 更新 tb_chat_session.question_id = 新题目id
5. 创建 tb_review_schedule（review_count=0, next_review_date=明天）
6. 返回 `{ "questionId": 新id, "message": "已加入复习队列" }`

---

## 模拟面试模块 `/api/mock`

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/mock/start` | 开始模拟面试，返回 sessionId + 第一题 |
| POST | `/api/mock/answer` | 提交回答，获取 AI 评分+追问（SSE） |
| POST | `/api/mock/finish` | 结束面试，生成报告 |
| GET | `/api/mock/report/{sessionId}` | 获取面试报告 |

**POST /api/mock/start 请求体：**
```json
{
  "scope": "ALL",
  "tags": ["Redis", "JVM"],
  "statusFilter": "UNKNOWN",
  "questionCount": 10
}
```

**POST /api/mock/answer 请求体：**
```json
{
  "sessionId": 1,
  "questionId": 5,
  "answer": "AQS 是基于 CLH 队列的..."
}
```
返回：SSE 流，内容包括评分（1-10）、漏洞指出、追问问题

答错规则：模拟面试评分 < 6 分时，重置该题 review_count=0，明天重新开始复习

---

## 专注模块 `/api/focus`

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/focus/start` | 开始专注，返回 sessionId |
| POST | `/api/focus/interrupt` | 记录一次中断 |
| POST | `/api/focus/end` | 结束专注，写入学习日志 |
| GET | `/api/focus/weekly-report` | 本周中断分析报告（AI生成） |

**POST /api/focus/start 请求体：**
```json
{
  "taskType": "REVIEW",
  "taskDesc": "复习 AQS 相关 3 道题"
}
```

**POST /api/focus/interrupt 请求体：**
```json
{
  "sessionId": 1,
  "fromTask": "REVIEW",
  "toTask": "FREE_CHAT",
  "reason": "想到了另一道不懂的题"
}
```

**POST /api/focus/end 请求体：**
```json
{
  "sessionId": 1,
  "pomodoroCount": 2
}
```
业务规则：结束后自动更新 tb_daily_log 当天的 focus_minutes、pomodoro_count、interrupt_count

---

## 稍后队列 `/api/inbox`

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/inbox` | 快速捕获一条想法 |
| GET | `/api/inbox/list` | 待处理列表 |
| POST | `/api/inbox/{id}/convert` | 转为题目或提醒 |
| DELETE | `/api/inbox/{id}` | 忽略（软删除） |

**POST /api/inbox/{id}/convert 请求体：**
```json
{
  "convertTo": "QUESTION",
  "extra": {}
}
```
业务规则：convertTo=QUESTION 时，用 content 作为 question_text 创建题目，状态 UNKNOWN，并加入遗忘曲线队列

---

## 提醒模块 `/api/reminder`

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/reminder` | 新增提醒 |
| PUT | `/api/reminder/{id}` | 编辑提醒 |
| DELETE | `/api/reminder/{id}` | 删除提醒 |
| GET | `/api/reminder/list` | 提醒列表 |
| PUT | `/api/reminder/{id}/toggle` | 开启/关闭 |

---

## 统计模块 `/api/stats`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/stats/daily` | 今日学习日志 |
| GET | `/api/stats/history` | 历史日志列表（最近30天） |
| GET | `/api/stats/brief` | 每日简报数据 |

**GET /api/stats/brief 返回结构：**
```json
{
  "todayReviewCount": 3,
  "daysUntilInterview": 7,
  "yesterdayNewUnknown": 2,
  "aiSuggestedPath": "① 先复习到期3道题（约20分钟）\n② 做1轮模拟面试（约30分钟）\n③ 处理稍后队列2条想法"
}
```
