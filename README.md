# 面试备战 App

面向 Java 后端开发者的面试备战工具，集成 AI 问答、遗忘曲线复习、模拟面试、专注锁定等功能。

## 技术栈

**后端**
- Spring Boot 3.x + MyBatis-Plus + MySQL 8 + Redis + RabbitMQ
- Spring AI + DeepSeek（OpenAI 兼容协议）
- SSE 流式输出

**Android 客户端**
- Java / minSdk 26 / targetSdk 34
- Retrofit2 + OkHttp + LiveData + ViewModel

## 核心功能

| 模块 | 说明 |
|------|------|
| 题库管理 | CRUD + 分类标签 |
| AI 问答 | SSE 流式对话，支持标记不会自动入库 |
| 遗忘曲线 | 5 轮复习间隔（1→2→4→7→15 天），自动调度 |
| 模拟面试 | AI 模拟面试官，自动评分与复盘 |
| 专注模式 | 番茄钟 + 中断日志 + 稍后队列 |
| 面经模块 | 面经记录 + 复盘报告 |
| 每日简报 | 定时任务 + AI 生成学习路径 |
| 统计模块 | 答题/复习/面试数据统计 |

## 快速开始

### 环境要求

- JDK 17+
- MySQL 8
- Redis
- RabbitMQ（可选）
- Android Studio（客户端开发）

### 1. 配置环境变量

复制 `.env.example` 为 `.env`，填入真实配置：

```bash
cp .env.example .env
```

```properties
DB_PASSWORD=你的数据库密码
DASHSCOPE_API_KEY=你的AI服务API Key
REDIS_PASSWORD=你的Redis密码（本地可留空）
RABBITMQ_PASSWORD=你的RabbitMQ密码（本地可用guest）
```

> **切勿将 `.env` 文件提交到 Git！**

### 2. 初始化数据库

创建数据库并执行建表脚本：

```sql
CREATE DATABASE interview_app DEFAULT CHARACTER SET utf8mb4;
```

建表脚本位于 `src/main/resources/schema.sql`。

### 3. 启动后端

```bash
./mvnw spring-boot:run
```

后端启动在 `http://localhost:8081`。

### 4. 启动 Android 客户端

用 Android Studio 打开 `android/` 目录，连接模拟器或真机运行即可。

模拟器访问本机后端地址：`http://10.0.2.2:8081`

## API 接口

主要接口前缀：`/api`

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/questions` | CRUD | 题目管理 |
| `/api/chat/ask` | POST (SSE) | AI 问答（流式） |
| `/api/review/today` | GET | 今日待复习题目 |
| `/api/review/complete` | POST | 完成复习 |
| `/api/review/skip` | POST | 跳过复习 |
| `/api/daily-brief` | GET | 每日简报 |
| `/api/mock-interview/start` | POST | 开始模拟面试 |
| `/api/focus/start` | POST | 开始专注 |
| `/api/notes` | CRUD | 面经笔记 |

## 遗忘曲线规则

```
复习间隔：第1次→1天  第2次→2天  第3次→4天  第4次→7天  第5次→15天
第5次完成后：状态自动升为 MASTERED，停止调度
跳过（SKIP）：next_review_date 顺延1天
答错 / 模拟面试不通过：重置为第1轮，明天重新开始
```

## 项目结构

```
├── src/main/java/com/interview/    # 后端源码
│   ├── common/                     # 统一返回、异常、工具
│   ├── config/                     # Spring 配置
│   ├── controller/                 # Controller 层
│   ├── service/                    # Service 层
│   ├── mapper/                     # MyBatis-Plus Mapper
│   ├── entity/                     # 数据库实体
│   ├── dto/                        # 请求/响应 DTO
│   └── job/                        # 定时任务
├── src/main/resources/
│   ├── application.yml             # 主配置（密钥从环境变量读取）
│   └── schema.sql                  # 建表脚本
└── android/                        # Android 客户端
    └── app/src/main/java/com/interview/
        ├── api/                    # Retrofit 接口
        ├── model/                  # 数据模型
        ├── ui/                     # Fragment / Activity
        ├── viewmodel/              # ViewModel
        └── util/                   # 工具类
```

## License

MIT
