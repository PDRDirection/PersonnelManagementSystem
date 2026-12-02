@echo off
chcp 65001 >nul
title 人事管理系统 - 启动器
echo ========================================
echo   人事管理系统 - 一键启动
echo ========================================
echo.

:: 1. MySQL (Laragon)
tasklist /FI "IMAGENAME eq mysqld.exe" 2>nul | find /I "mysqld.exe" >nul
if errorlevel 1 (
  echo [1/3] 正在启动 MySQL 8.4 ...
  start "" /min "D:\laragon\bin\mysql\mysql-8.4.3-winx64\bin\mysqld.exe" --datadir=D:\laragon\data\mysql-8.4 --port=3306
  timeout /t 8 /nobreak >nul
) else (
  echo [1/3] MySQL 已在运行
)

:: 2. 后端 Spring Boot (8081)
netstat -ano | findstr ":8081" | findstr "LISTENING" >nul
if errorlevel 1 (
  echo [2/3] 正在启动后端服务 ...
  start "" /min "E:\MyProject\tools\jdk-17.0.21+9\bin\java.exe" -jar "E:\MyProject\PersonnelManagementSystem\backend\target\pms-backend-1.0.0.jar"
  timeout /t 12 /nobreak >nul
) else (
  echo [2/3] 后端已在运行
)

:: 3. 前端静态服务 (8765)
netstat -ano | findstr ":8765" | findstr "LISTENING" >nul
if errorlevel 1 (
  echo [3/3] 正在启动前端页面服务 ...
  start "" /min python -m http.server 8765 --bind 127.0.0.1 --directory "E:\MyProject\PersonnelManagementSystem"
  timeout /t 3 /nobreak >nul
) else (
  echo [3/3] 前端服务已在运行
)

echo.
echo 启动完成，正在打开浏览器...
start "" "http://127.0.0.1:8765/login.html"
echo.
echo 默认超级管理员账号: admin  密码: admin1111
echo 如需停止服务，关闭对应的命令行窗口即可。
pause
