# 人事管理系统 - 开发约定

技术栈: Vue 3 (CDN, 单文件页) + Spring Boot 3 + Spring MVC + MyBatis + MySQL (Laragon)

## 硬性规则

1. **所有删除功能一律软删除**: 业务表必须含 `deleted TINYINT NOT NULL DEFAULT 0` 列; 删除操作只能 `UPDATE ... SET deleted = 1`, 禁止物理 `DELETE`; 所有查询(列表/详情/统计/唯一性校验)必须过滤 `deleted = 0`。
2. 密码一律 BCrypt 加密存储, 接口返回前必须置空 password 字段。
3. 除 `/api/auth/login` 和 `/api/auth/register` 外, 所有 `/api/**` 接口必须经过 JWT 拦截器。

## 结构

- `backend/` - Spring Boot 后端 (com.example.pms), 统一 `Result{code,message,data}` 返回, 分页用 `PageResult{total,list}`
- `index.html` - 主框架页(登录守卫 + 各业务模块面板)
- `login.html` - 登录/注册页

## 环境

- MySQL: `D:\laragon\bin\mysql\mysql-8.4.3-winx64`, 库名 `personnel_management`, root 密码为空
- 便携工具链: `E:\MyProject\tools\jdk-17.0.21+9`, `E:\MyProject\tools\apache-maven-3.9.9`
- 构建: 设 JAVA_HOME 后在 backend 目录 `mvn -DskipTests package`; 运行 `target\pms-backend-1.0.0.jar` (端口 8081)
