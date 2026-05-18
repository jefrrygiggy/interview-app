#!/bin/bash
# ============================================
# 面试备战 App - 一键部署脚本
# 目标服务器: 117.72.104.84
# 用法: bash deploy.sh
# ============================================

set -e

SERVER="117.72.104.84"
USER="root"
APP_DIR="/opt/interview"
JAR_NAME="app.jar"
LOCAL_JAR="E:/javaweb/demo/target/interview-app-0.0.1-SNAPSHOT.jar"
LOCAL_SCHEMA="E:/javaweb/demo/src/main/resources/schema.sql"

echo "========================================="
echo "  面试备战 App 部署脚本"
echo "  服务器: ${SERVER}"
echo "========================================="

# 检查本地 JAR 是否存在
if [ ! -f "$LOCAL_JAR" ]; then
    echo "[错误] JAR 文件不存在: $LOCAL_JAR"
    echo "请先运行: ./mvnw clean package -DskipTests"
    exit 1
fi

echo ""
echo ">>> Step 1/7: 测试 SSH 连接..."
ssh -o ConnectTimeout=10 -o StrictHostKeyChecking=no ${USER}@${SERVER} "echo '连接成功'" || {
    echo "[错误] 无法连接服务器，请检查 IP 和密码"
    exit 1
}

echo ""
echo ">>> Step 2/7: 安装基础环境 (JDK17 + MySQL + Redis)..."
ssh ${USER}@${SERVER} << 'REMOTE_STEP2'
set -e

# 检查并安装 JDK 17
if ! java -version 2>&1 | grep -q "17"; then
    echo "  安装 JDK 17..."
    apt-get update -qq
    apt-get install -y -qq openjdk-17-jdk-headless
    echo "  JDK 17 安装完成: $(java -version 2>&1 | head -1)"
else
    echo "  JDK 17 已安装"
fi

# 检查并安装 MySQL
if ! command -v mysql &> /dev/null; then
    echo "  安装 MySQL..."
    DEBIAN_FRONTEND=noninteractive apt-get install -y -qq mysql-server
    systemctl enable mysql
    systemctl start mysql
    echo "  MySQL 安装完成: $(mysql --version | head -1)"
else
    echo "  MySQL 已安装"
    systemctl start mysql 2>/dev/null || true
fi

# 检查并安装 Redis
if ! command -v redis-server &> /dev/null; then
    echo "  安装 Redis..."
    apt-get install -y -qq redis-server
    systemctl enable redis-server
    systemctl start redis-server
    echo "  Redis 安装完成"
else
    echo "  Redis 已安装"
    systemctl start redis-server 2>/dev/null || true
fi

echo "  环境安装完成"
REMOTE_STEP2

echo ""
echo ">>> Step 3/7: 配置 MySQL..."
ssh ${USER}@${SERVER} << 'REMOTE_STEP3'
set -e

# 设置 root 密码（如果还没设的话）
mysql -e "ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY 'katelinna';" 2>/dev/null || true

# 验证连接
mysql -u root -pkatelinna -e "SELECT 1 AS test;" 2>/dev/null && echo "  MySQL 连接成功" || {
    echo "[错误] MySQL root 密码设置失败"
    exit 1
}

# 建库
mysql -u root -pkatelinna -e "CREATE DATABASE IF NOT EXISTS interview_app DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;" 2>/dev/null
echo "  数据库 interview_app 已就绪"

REMOTE_STEP3

echo ""
echo ">>> Step 4/7: 上传 schema.sql 并导入..."
scp -o StrictHostKeyChecking=no "$LOCAL_SCHEMA" ${USER}@${SERVER}:/tmp/schema.sql
ssh ${USER}@${SERVER} << 'REMOTE_STEP4'
set -e
mysql -u root -pkatelinna interview_app < /tmp/schema.sql 2>/dev/null
TABLE_COUNT=$(mysql -u root -pkatelinna interview_app -e "SHOW TABLES;" 2>/dev/null | grep -c "tb_")
echo "  导入完成，共 $TABLE_COUNT 张表"
REMOTE_STEP4

echo ""
echo ">>> Step 5/7: 上传 JAR 文件 ($(du -h "$LOCAL_JAR" | cut -f1))..."
ssh ${USER}@${SERVER} "mkdir -p ${APP_DIR}"
scp -o StrictHostKeyChecking=no "$LOCAL_JAR" ${USER}@${SERVER}:${APP_DIR}/${JAR_NAME}
echo "  JAR 上传完成"

echo ""
echo ">>> Step 6/7: 配置防火墙..."
ssh ${USER}@${SERVER} << 'REMOTE_STEP6'
set -e
ufw allow 22/tcp 2>/dev/null || true
ufw allow 8081/tcp 2>/dev/null || true
echo "y" | ufw enable 2>/dev/null || true
echo "  防火墙已配置 (开放 22, 8081)"
REMOTE_STEP6

echo ""
echo ">>> Step 7/7: 启动应用..."
ssh ${USER}@${SERVER} << 'REMOTE_STEP7'
set -e
APP_DIR="/opt/interview"

# 停止旧进程
pkill -f "app.jar" 2>/dev/null || true
sleep 2

# 创建 systemd 服务（推荐方式，比 nohup 更可靠）
cat > /etc/systemd/system/interview-app.service << 'EOF'
[Unit]
Description=Interview App
After=network.target mysql.service redis-server.service

[Service]
Type=simple
User=root
WorkingDirectory=/opt/interview
ExecStart=/usr/bin/java -jar /opt/interview/app.jar \
  --server.port=8081 \
  --spring.datasource.url=jdbc:mysql://localhost:3306/interview_app?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true \
  --spring.datasource.username=root \
  --spring.datasource.password=katelinna \
  --spring.redis.host=127.0.0.1 \
  --spring.redis.port=6379 \
  --spring.ai.openai.base-url=https://api.deepseek.com \
  --spring.ai.openai.api-key=sk-c4d2ac3abdeb469b9a65a1d50cc5d870 \
  --spring.ai.openai.chat.options.model=deepseek-chat \
  --logging.level.com.interview=info
Restart=on-failure
RestartSec=10
StandardOutput=journal
StandardError=journal

[Install]
WantedBy=multi-user.target
EOF

systemctl daemon-reload
systemctl enable interview-app
systemctl start interview-app

echo "  等待应用启动..."
sleep 15

# 健康检查
HEALTH=$(curl -s http://localhost:8081/actuator/health 2>/dev/null)
if echo "$HEALTH" | grep -q "UP"; then
    echo "  应用启动成功! 健康检查: UP"
else
    echo "  应用可能还在启动中，检查日志:"
    journalctl -u interview-app --no-pager -n 30
fi

REMOTE_STEP7

echo ""
echo "========================================="
echo "  部署完成!"
echo "========================================="
echo ""
echo "  API 地址: http://${SERVER}:8081"
echo "  健康检查: http://${SERVER}:8081/actuator/health"
echo ""
echo "  常用命令:"
echo "    查看状态:  ssh root@${SERVER} systemctl status interview-app"
echo "    查看日志:  ssh root@${SERVER} journalctl -u interview-app -f"
echo "    重启服务:  ssh root@${SERVER} systemctl restart interview-app"
echo "    停止服务:  ssh root@${SERVER} systemctl stop interview-app"
echo ""
