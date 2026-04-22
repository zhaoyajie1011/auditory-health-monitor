#!/bin/bash
# ============================================================
# 前后端一体化打包脚本
# 执行后：
#   1. 构建前端，输出到 ahm-admin/src/main/resources/static
#   2. Maven 打包后端，生成 ahm-admin/target/ahm-admin.jar
#   3. 部署时只需运行 java -jar ahm-admin.jar
# ============================================================

set -e

# 获取脚本所在目录的绝对路径
ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"

echo "=============================="
echo " Step 1: 构建前端 (npm run build)"
echo "=============================="
cd "$ROOT_DIR/ahm-ui"
npm run build:prod

echo ""
echo "=============================="
echo " Step 2: 构建后端 (mvn package)"
echo "=============================="
cd "$ROOT_DIR"
/Users/zhaoyajie/apache-maven-3.9.9/bin/mvn clean package -DskipTests

echo ""
echo "=============================="
echo " ✅ 打包完成！"
echo "    JAR 路径: ahm-admin/target/ahm-admin.jar"
echo "    启动命令: java -jar ahm-admin/target/ahm-admin.jar"
echo "    访问地址: http://localhost:8080"
echo "=============================="

