@echo off
chcp 65001 > nul
:: ============================================================
:: 前后端一体化打包脚本 (Windows)
:: ============================================================

set ROOT_DIR=%~dp0

echo ==============================
echo  Step 1: 构建前端 (npm run build)
echo ==============================
cd /d "%ROOT_DIR%ahm-ui"
call npm run build:prod
if %errorlevel% neq 0 ( echo [ERROR] 前端构建失败 & exit /b 1 )

echo.
echo ==============================
echo  Step 2: 构建后端 (mvn package)
echo ==============================
cd /d "%ROOT_DIR%"
call /Users/zhaoyajie/apache-maven-3.9.9/bin/mvn clean package -DskipTests
if %errorlevel% neq 0 ( echo [ERROR] 后端构建失败 & exit /b 1 )

echo.
echo ==============================
echo  打包完成！
echo  JAR 路径: ahm-admin\target\ahm-admin.jar
echo  启动命令: java -jar ahm-admin\target\ahm-admin.jar
echo  访问地址: http://localhost:8080
echo ==============================
pause
