CREATE DATABASE IF NOT EXISTS interview_app
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE interview_app;

-- 1. 面经表
CREATE TABLE IF NOT EXISTS tb_interview_note (
    id                BIGINT PRIMARY KEY AUTO_INCREMENT,
    company           VARCHAR(100) NOT NULL COMMENT '公司名',
    position          VARCHAR(100) NOT NULL COMMENT '岗位',
    interview_date    DATE         COMMENT '面试日期',
    round             TINYINT      COMMENT '几面',
    interviewer_style VARCHAR(200) COMMENT '面试官风格',
    difficulty        TINYINT      COMMENT '难度 1-5',
    result            VARCHAR(20)  DEFAULT 'PENDING' COMMENT 'PASS/FAIL/PENDING',
    content           TEXT         COMMENT '面经内容',
    is_deleted        TINYINT      DEFAULT 0,
    created_at        DATETIME     DEFAULT NOW(),
    updated_at        DATETIME     DEFAULT NOW()
);

-- 2. 题目表
CREATE TABLE IF NOT EXISTS tb_question (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    note_id       BIGINT      COMMENT '关联面经，可为空',
    question_text TEXT        NOT NULL COMMENT '题干',
    my_answer     TEXT        COMMENT '我的回答',
    ai_answer     TEXT        COMMENT 'AI 参考答案',
    status        VARCHAR(20) DEFAULT 'UNKNOWN' COMMENT 'UNKNOWN/LEARNING/MASTERED',
    source        VARCHAR(20) DEFAULT 'MANUAL'  COMMENT 'MANUAL/AI_CHAT/INTERVIEW',
    tags          JSON        COMMENT '["Redis","并发"]',
    is_deleted    TINYINT     DEFAULT 0,
    created_at    DATETIME    DEFAULT NOW(),
    updated_at    DATETIME    DEFAULT NOW()
);

-- 3. 题目关联关系表
CREATE TABLE IF NOT EXISTS tb_question_relation (
    id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
    question_id         BIGINT      NOT NULL,
    related_question_id BIGINT      NOT NULL,
    relation_type       VARCHAR(50) DEFAULT 'SAME_TOPIC',
    created_at          DATETIME    DEFAULT NOW()
);

-- 4. 遗忘曲线复习计划表
CREATE TABLE IF NOT EXISTS tb_review_schedule (
    id               BIGINT PRIMARY KEY AUTO_INCREMENT,
    question_id      BIGINT      NOT NULL,
    review_count     INT         DEFAULT 0    COMMENT '已复习次数，0表示未开始',
    next_review_date DATE        NOT NULL     COMMENT '下次复习日期',
    last_review_date DATE        COMMENT '上次复习日期',
    status           VARCHAR(20) DEFAULT 'PENDING' COMMENT 'PENDING/DONE/SKIPPED',
    created_at       DATETIME    DEFAULT NOW()
);

-- 5. AI 对话会话表
CREATE TABLE IF NOT EXISTS tb_chat_session (
    id           BIGINT PRIMARY KEY AUTO_INCREMENT,
    question_id  BIGINT      COMMENT '关联题目，可为空',
    session_type VARCHAR(20) DEFAULT 'FREE' COMMENT 'FREE/MOCK_INTERVIEW/REVIEW',
    report       TEXT        COMMENT '模拟面试复盘报告',
    created_at   DATETIME    DEFAULT NOW()
);

-- 6. AI 对话消息表
CREATE TABLE IF NOT EXISTS tb_chat_message (
    id         BIGINT PRIMARY KEY AUTO_INCREMENT,
    session_id BIGINT      NOT NULL,
    role       VARCHAR(10) NOT NULL COMMENT 'user/assistant',
    content    TEXT        NOT NULL,
    created_at DATETIME    DEFAULT NOW()
);

-- 7. 自定义提醒表
CREATE TABLE IF NOT EXISTS tb_reminder (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    title       VARCHAR(200) NOT NULL,
    content     TEXT,
    remind_time TIME         NOT NULL COMMENT '提醒时间',
    repeat_type VARCHAR(20)  DEFAULT 'DAILY' COMMENT 'ONCE/DAILY/WEEKLY',
    repeat_days VARCHAR(20)  COMMENT '1,3,5 表示周一三五',
    is_active   TINYINT      DEFAULT 1,
    is_deleted  TINYINT      DEFAULT 0,
    created_at  DATETIME     DEFAULT NOW()
);

-- 8. 专注会话表
CREATE TABLE IF NOT EXISTS tb_focus_session (
    id               BIGINT PRIMARY KEY AUTO_INCREMENT,
    task_type        VARCHAR(50)  COMMENT 'REVIEW/MOCK_INTERVIEW/INPUT_NOTE/FREE_CHAT',
    task_desc        VARCHAR(200) COMMENT '任务描述',
    start_time       DATETIME,
    end_time         DATETIME,
    duration_minutes INT          DEFAULT 0,
    pomodoro_count   INT          DEFAULT 0 COMMENT '完成番茄钟数量',
    status           VARCHAR(20)  DEFAULT 'ACTIVE' COMMENT 'ACTIVE/COMPLETED/ABANDONED',
    created_at       DATETIME     DEFAULT NOW()
);

-- 9. 专注中断日志表
CREATE TABLE IF NOT EXISTS tb_focus_interrupt (
    id             BIGINT PRIMARY KEY AUTO_INCREMENT,
    session_id     BIGINT       NOT NULL,
    from_task      VARCHAR(100) COMMENT '从哪个任务切走',
    to_task        VARCHAR(100) COMMENT '切到哪个任务',
    reason         VARCHAR(200) COMMENT '中断原因',
    interrupted_at DATETIME     DEFAULT NOW()
);

-- 10. 稍后处理队列表
CREATE TABLE IF NOT EXISTS tb_inbox (
    id           BIGINT PRIMARY KEY AUTO_INCREMENT,
    content      TEXT        NOT NULL COMMENT '捕获的想法',
    source_task  VARCHAR(100) COMMENT '在哪个任务中捕获的',
    status       VARCHAR(20) DEFAULT 'PENDING' COMMENT 'PENDING/CONVERTED/DISMISSED',
    converted_to VARCHAR(50) COMMENT 'QUESTION/REMINDER/NOTE',
    converted_id BIGINT      COMMENT '转换后的记录id',
    created_at   DATETIME    DEFAULT NOW()
);

-- 11. 每日学习日志表
CREATE TABLE IF NOT EXISTS tb_daily_log (
    id                 BIGINT PRIMARY KEY AUTO_INCREMENT,
    log_date           DATE     NOT NULL UNIQUE,
    focus_minutes      INT      DEFAULT 0 COMMENT '专注总时长（分钟）',
    pomodoro_count     INT      DEFAULT 0 COMMENT '完成番茄钟数',
    review_count       INT      DEFAULT 0 COMMENT '复习题目数',
    new_question_count INT      DEFAULT 0 COMMENT '新录入题目数',
    interrupt_count    INT      DEFAULT 0 COMMENT '中断次数',
    ai_comment         TEXT     COMMENT 'AI 生成的当日点评和明日建议',
    created_at         DATETIME DEFAULT NOW()
);

-- 12. 番茄钟记录表
CREATE TABLE IF NOT EXISTS tb_pomodoro (
    id         BIGINT PRIMARY KEY AUTO_INCREMENT,
    session_id BIGINT   COMMENT '关联专注会话',
    start_time DATETIME,
    end_time   DATETIME,
    completed  TINYINT  DEFAULT 0 COMMENT '是否完整完成',
    summary    TEXT     COMMENT '本轮完成内容小结',
    created_at DATETIME DEFAULT NOW()
);
