# 人事管理系统（PMS）

一套可直接运行的企业人事管理全栈系统：**员工档案、组织架构、考勤、请假、绩效、公告、消息通知、招聘候选人、数据看板**。

后端为 Spring Boot 三层架构（Controller → Service → Mapper），前端为轻量原生页面，零构建、零依赖、打开即用。

---

## 技术栈

| 层 | 技术 |
|---|---|
| 后端 | Spring Boot 3 · Java 17 · Spring Validation · Spring Security Crypto（BCrypt） |
| 持久层 | MyBatis（XML Mapper）+ MySQL 8 |
| 鉴权 | JWT（jjwt），无状态登录，Token 有效期可配置 |
| 前端 | 原生 HTML / CSS / JavaScript（`index.html`、`login.html`、`profile.html`） |
| 构建 | Maven |
| 测试 | JUnit 5 + Spring Boot Test |

---

## 功能模块

- **认证与权限**：JWT 登录、BCrypt 密码存储、角色区分（管理员 / 普通员工）
- **员工管理**：档案增删改查、员工 360 视图（档案 + 考勤 + 请假 + 绩效一屏汇总）
- **组织架构**：部门树、汇报关系可视化
- **考勤管理**：打卡记录与统计
- **请假流程**：申请、审批、状态流转
- **绩效评估**：周期评审记录与查询
- **公告通知**：发布、分类、未读筛选
- **招聘管理**：候选人信息跟踪
- **数据看板**：在岗人数、部门分布、待办事项汇总

---

## 项目结构

```
.
├── backend/                     # Spring Boot 服务（端口 8081）
│   ├── src/main/java/com/example/pms/
│   │   ├── controller/          # 10 个 REST 控制器
│   │   ├── service/             # 业务逻辑
│   │   ├── mapper/              # MyBatis 接口
│   │   ├── entity/ dto/ vo/     # 数据模型分层
│   │   └── config/ util/        # JWT、拦截器、统一响应
│   ├── src/main/resources/
│   │   ├── application.yml      # 配置（数据库/JWT 均支持环境变量注入）
│   │   └── mapper/*.xml         # SQL 映射
│   └── src/test/java/           # JUnit 测试
├── database/                    # 建表脚本（公告 / 请假 / 绩效）
├── docs/                        # 设计与验收文档
├── index.html                   # 主界面（SPA 风格单页）
├── login.html  profile.html     # 登录 / 个人中心
├── common.js                    # 前端公共逻辑（请求封装、鉴权、渲染）
└── start.bat                    # 一键启动（MySQL → 后端 → 浏览器）
```

**规模**：90 个 Java 源文件、10 个控制器、3 张业务表脚本、3 个前端页面。

---

## 快速开始

### 1. 准备环境

- JDK 17+
- Maven 3.8+
- MySQL 8（推荐用 Laragon 一键起库，`start.bat` 默认检测 `mysqld.exe`）

### 2. 建库并导入表结构

```sql
CREATE DATABASE personnel_management DEFAULT CHARSET utf8mb4;
```

依次执行 `database/` 下的 SQL 脚本。

### 3. 配置（推荐用环境变量，不要把密码写进文件）

| 变量 | 说明 | 默认值 |
|---|---|---|
| `DB_URL` | JDBC 连接串 | `jdbc:mysql://127.0.0.1:3306/personnel_management?...` |
| `DB_USERNAME` | 数据库账号 | `root` |
| `DB_PASSWORD` | 数据库密码 | 空 |
| `JWT_SECRET` | JWT 签名密钥（生产必须替换为 ≥32 字节随机值） | 内置开发密钥 |

### 4. 启动

```bash
# 方式一：一键启动（Windows）
start.bat

# 方式二：手动
cd backend && mvn spring-boot:run
```

打开 `http://localhost:8081/index.html`，使用登录页进入系统。

---

## 工程要点

- **分层清晰**：Entity / DTO / VO 分离，Controller 只做参数校验与编排，业务全在 Service
- **统一响应结构**：全局异常处理 + 统一返回体，前端只需处理一套格式
- **无状态鉴权**：JWT + 拦截器，服务可水平扩展
- **配置外置**：数据库与密钥全部走环境变量，仓库内不含任何真实凭据
- **零构建前端**：不引入 npm 依赖，部署时只需静态文件 + 后端

---

## 后续可扩展

- [ ] 前后端分离重构（Vue 3 + Vite）
- [ ] 考勤与请假对接企业微信 / 钉钉审批
- [ ] 导出 Excel 报表（员工花名册、月度考勤）
- [ ] 单元测试覆盖核心 Service 层

---

## License

MIT
