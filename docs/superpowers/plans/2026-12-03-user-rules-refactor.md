# 人事管理系统按 User_rules.md 重构实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 按 `E:\MyProject\User_rules.md` 的代码质量与重构规范，对现有人事管理系统做小步、可验证的重构，消除硬编码、重复代码、过长函数/参数与神秘命名，并补齐测试、版本控制和交付文档。

**Architecture:** 后端保持 Spring Boot 3 + MyBatis 分层不变，用常量类、查询对象、通用断言/CSV 工具收口重复逻辑；前端保持 Vue 3 CDN 单页结构，用 `config.js` + `common.js` 收口配置、状态字典与通用 CRUD 助手。先建立 Git 基线作为原代码备份，再按“测试先行/特征测试 → 小步改造 → 构建与接口回归 → 提交”的顺序推进。不修改数据库结构和数据。

**Tech Stack:** Java 17、Spring Boot 3.3.5、MyBatis 3.0.3、MySQL 8.4、Vue 3 (CDN)、Node.js 22、Puppeteer-core + Edge。

**Spec:** `E:\MyProject\User_rules.md`（用户规则）与 `E:\MyProject\PersonnelManagementSystem\AGENTS.md`（项目硬性规则）。

## Global Constraints

- 所有回复使用中文；关键、难懂代码补中文注释，注释解释“为什么”而不是“做什么”。
- 所有删除必须软删除：`deleted = 0` 过滤不可丢失；禁止物理 `DELETE`。
- 除 `/api/auth/login`、`/api/auth/register` 外，所有 `/api/**` 必须经过 JWT 拦截器。
- 密码 BCrypt 存储，任何接口返回前必须置空 `password`。
- 后端端口固定 `8081`；数据库 `personnel_management`；本次重构不改表结构、不改生产数据。
- 消除硬编码：重复出现的数值/字符串提取为常量；前端 API 地址集中到 `config.js`。
- 函数尽量不超过 20 行；过长函数拆分，过长参数列表改参数对象。
- 命名使用有意义的完整单词；领域缩写仅保留约定俗成的循环变量。
- 每次只做一个小改动，构建/测试通过后提交；不覆盖用户或其他工具的并发修改，编辑前先读文件。
- 交付物：测试报告（含对话上下文与全部用例结果）；用户确认后再生成使用说明书/最佳实践。

## 非目标（有意不做的规则项）

- 不为 `phone` / `email` 引入值对象（“基本类型偏执”）：Bean Validation 已覆盖格式与长度，值对象会显著扩大改动面且无业务收益；在测试报告中记录为规则例外。
- 不拆分 `UserServiceImpl`：当前 148 行、10 个方法，职责仍围绕账号；若后续继续增长，再按“认证/个人资料”与“账号管理”拆分。
- 不修改数据库结构与数据；不引入新的前端框架或构建工具。

## Review Focus

- 重构后所有既有 API 契约保持不变：请求参数名、`Result{code,message,data}` 结构、分页 `PageResult{total,list}`、CSV 文件名/表头/列顺序。
- Mapper 改为查询对象后，软删除过滤 `deleted = 0` 不能在任何列表/统计/详情 SQL 中丢失。
- CSV 导出必须继续带 UTF-8 BOM，Excel 打开中文不乱码；导出仍随当前筛选条件。
- 通知扇出必须仍覆盖所有启用状态的超级管理员；转正仍只允许 `PROBATION → FORMAL` 并记录转正日期。
- 前端重命名与通用助手改造后，登录、8 个菜单、通知中心、个人中心、导出下载均需真实浏览器回归。

---

### Task 1: 建立 Git 基线（原代码备份）

**Files:**
- Create: `.gitignore`

**Interfaces:**
- Consumes: 当前工作区文件。
- Produces: 一个可回滚的 Git 基线提交，后续每个任务独立提交。

- [ ] **Step 1: 创建 `.gitignore`**

```gitignore
backend/target/
*.log
.idea/
.vscode/
node_modules/
tests/e2e/node_modules/
screenshots/
*.bak
```

- [ ] **Step 2: 初始化仓库并提交基线**

```powershell
git init
git config user.name "PMS Refactor"
git config user.email "pms-refactor@local"
git add -A
git commit -m "chore: baseline before user-rules refactor"
```

- [ ] **Step 3: 验证基线**

Run: `git log --oneline -1`；`git status --short`
Expected: 显示基线提交；工作区干净。

---

### Task 2: 后端常量与配置收口

**Files:**
- Create: `backend/src/main/java/com/example/pms/common/BusinessConst.java`
- Modify: `common/PageParam.java`、`common/CsvUtil.java`、`common/JwtTokenProvider.java`、`config/AuthInterceptor.java`
- Modify: `service/impl/*.java`、`controller/*.java` 中重复的状态/角色/通知类型/导出上限
- Test: `backend/src/test/java/com/example/pms/common/PageParamTest.java`

**Interfaces:**
- Produces:
  - `BusinessConst.Page.MIN_PAGE / DEFAULT_SIZE / MAX_SIZE`
  - `BusinessConst.Export.MAX_ROWS / UTF8_BOM / CONTENT_TYPE`
  - `BusinessConst.EmploymentType.PROBATION / FORMAL`
  - `BusinessConst.AttendanceStatus.*`、`SalaryStatus.*`、`CandidateStatus.*`
  - `BusinessConst.Role.SUPER_ADMIN / USER`
  - `BusinessConst.NotificationType.*`
  - `BusinessConst.Auth.HEADER / BEARER_PREFIX`
  - `BusinessConst.Jwt.MILLIS_PER_MINUTE`

- [ ] **Step 1: 加测试依赖并写 `PageParamTest`（特征测试）**

在 `pom.xml` 增加 `spring-boot-starter-test`（`test` scope），测试：页码小于 1 归一为 1；每页大于 100 截断为 100；`offset()` 为 `(page-1)*size`。

- [ ] **Step 2: 运行测试确认当前行为**

Run: `mvn -q -Dtest=PageParamTest test`
Expected: PASS（重构前先锁定现有行为）。

- [ ] **Step 3: 创建 `BusinessConst` 并替换魔法值**

只替换 Java 代码中的重复字符串/数值；MyBatis XML 内的 SQL 字面量保留，并加一行注释说明它们与常量对应。`CsvUtil` 的 BOM 字节与 `10000` 导出上限改为常量引用。

- [ ] **Step 4: 构建并回归**

Run: `mvn -q test`；`mvn -q -DskipTests package`
Expected: 全部测试通过，打包成功。

- [ ] **Step 5: 提交**

```powershell
git add -A
git commit -m "refactor(backend): centralize business constants and page limits"
```

---

### Task 3: 后端查询对象（消除过长参数列表与数据泥团）

**Files:**
- Create: `dto/query/PageQuery.java`
- Create: `dto/query/EmployeeQuery.java`
- Create: `dto/query/AttendanceQuery.java`
- Create: `dto/query/SalaryQuery.java`
- Create: `dto/query/CandidateQuery.java`
- Modify: `mapper/EmployeeMapper.java`、`AttendanceMapper.java`、`SalaryMapper.java`、`CandidateMapper.java`
- Modify: `resources/mapper/EmployeeMapper.xml`、`AttendanceMapper.xml`、`SalaryMapper.xml`、`CandidateMapper.xml`
- Modify: `service/EmployeeService.java`、`AttendanceService.java`、`SalaryService.java`、`CandidateService.java` 及对应 `impl`
- Modify: 四个业务 Controller 的 `page` / `export`
- Test: `backend/src/test/java/com/example/pms/dto/query/PageQueryTest.java`

**Interfaces:**
- `PageQuery`：`int getOffset()/setOffset`、`int getSize()/setSize`、`void apply(PageParam pageParam)`、`void applyExport()`。
- `AttendanceQuery` 构造：`(String employeeKeyword, LocalDate startDate, LocalDate endDate, String status)`；其余查询对象构造参数为各自筛选字段。
- Mapper 签名统一为：`List<T> findPage(XxxQuery query)`、`long count(XxxQuery query)`；XML 继续使用 `#{keyword}` / `#{offset}` / `#{size}`（MyBatis 可读取继承属性）。
- Service：`PageResult<T> page(XxxQuery query)`、`List<T> listForExport(XxxQuery query)`。

- [ ] **Step 1: 写 `PageQueryTest` 并确认失败**

测试 `apply(PageParam.of(0, 1000))` 后 offset 为 0、size 为 100；`applyExport()` 后 offset 为 0、size 为 `Export.MAX_ROWS`。

Run: `mvn -q -Dtest=PageQueryTest test`
Expected: FAIL（类不存在）。

- [ ] **Step 2: 实现查询对象**

`PageQuery` 复用 `PageParam` 的归一化逻辑，不重复写 min/max 判断。

- [ ] **Step 3: 迁移四个模块**

Controller 构造查询对象并调用 `apply(PageParam.of(page, size))`；导出调用 `applyExport()`。Mapper XML 的筛选条件与排序保持不变，确保 `deleted = 0` 仍在。

- [ ] **Step 4: 构建并 curl 回归**

Run: `mvn -q test`；`mvn -q -DskipTests package`；重启后端后依次请求四个列表接口与四个导出接口。
Expected: HTTP 200；列表总数/分页正常；CSV 首字节为 `EF BB BF`。

- [ ] **Step 5: 提交**

```powershell
git add -A
git commit -m "refactor(backend): replace long mapper parameter lists with query objects"
```

---

### Task 4: 后端重复代码与长方法治理

**Files:**
- Create: `common/StatusDict.java`
- Create: `common/AssertUtil.java`
- Modify: `common/CsvUtil.java`
- Modify: `controller/EmployeeController.java`、`AttendanceController.java`、`SalaryController.java`、`CandidateController.java`
- Modify: `service/impl/EmployeeServiceImpl.java`、`AttendanceServiceImpl.java`、`SalaryServiceImpl.java`、`CandidateServiceImpl.java`、`UserServiceImpl.java`
- Test: `CsvUtilTest.java`、`StatusDictTest.java`、`EmployeeServiceImplTest.java`、`AttendanceServiceImplTest.java`、`UserServiceImplTest.java`

**Interfaces:**
- `CsvUtil.write(HttpServletResponse response, String filename, String[] headers, List<T> rows, Function<T, String[]> rowMapper)`。
- `StatusDict.attendance(String)`、`salary(String)`、`candidate(String)`、`employmentType(String)`、`role(String)`。
- `AssertUtil.requireFound(T value, String message)`：为空抛 `IllegalArgumentException`，否则返回原值。

- [ ] **Step 1: 写工具与服务测试（先运行，确认现状）**

覆盖：CSV 逗号/引号/换行转义、BOM、表头；状态字典中文映射；员工转正拒绝非试用、创建默认值；考勤异常才通知；用户重复名拒绝、角色归一化、返回密码置空。

- [ ] **Step 2: 实现通用工具并替换重复代码**

四个 Controller 的 `export` 改为“表头常量 + `toRow` 方法 + 泛型 `CsvUtil.write`”，删除手写 `ArrayList` 循环和局部 `HashMap`。Service 用 `AssertUtil` 替换重复判空，用 `StatusDict` 生成通知文案。

- [ ] **Step 3: 拆分 `UserServiceImpl` 重复构造**

提取 `buildUser(username, rawPassword, realName, role)` 与 `normalizeRole(role)`；`register` 与 `create` 复用。

- [ ] **Step 4: 构建、测试、接口回归**

Run: `mvn -q test`；`mvn -q -DskipTests package`；curl 验证四个导出、转正、通知未读数。
Expected: 全部通过，CSV 中文与 BOM 正常。

- [ ] **Step 5: 提交**

```powershell
git add -A
git commit -m "refactor(backend): extract csv/status/assert helpers and split long methods"
```

---

### Task 5: 前端配置与共享助手

**Files:**
- Create: `config.js`
- Modify: `common.js`、`login.html`、`index.html`、`profile.html`
- Test: `tests/test_common.js`

**Interfaces:**
- `window.PMS_CONFIG = { apiBase, pageSize, notificationPageSize, maxBadge }`。
- `buildQuery(params): string`：过滤 `undefined/null/''`，返回 `?a=1&b=2` 或 `''`。
- `pmsStatusText(kind, value): string`：`attendance/salary/candidate/employmentType/role`。
- `pageCount(state): number`。
- `fillForm(state, record, defaults): void`。
- `saveEntity(state, api, body, reload): Promise<boolean>`。
- `authHeaders(extra): object`。

- [ ] **Step 1: 写 `tests/test_common.js`（Node `vm` 沙箱）**

覆盖 `buildQuery` 过滤与编码、`pmsStatusText` 五类映射、`pageCount` 向上取整、`fillForm` 空记录/编辑记录/0 值保留、`API_BASE` 从 `PMS_CONFIG` 读取。

- [ ] **Step 2: 创建 `config.js` 并改造 `common.js`**

`common.js` 从 `PMS_CONFIG` 读取配置并提供上述纯函数；`downloadCsv` 复用 `authHeaders`。

- [ ] **Step 3: 三个页面接入**

`login.html`、`profile.html`、`index.html` 在 `common.js` 之前引入 `config.js`；`login.html` 删除本地 `API_BASE` 与重复 fetch，提取 `postJson`。

- [ ] **Step 4: 运行前端单测**

Run: `node tests/test_common.js`
Expected: 所有断言通过，退出码 0。

- [ ] **Step 5: 提交**

```powershell
git add -A
git commit -m "refactor(frontend): centralize config and shared query/status/form helpers"
```

---

### Task 6: 前端重复代码与长函数治理

**Files:**
- Modify: `index.html`
- Modify: `common.js`（新增 `saveEntity` / `pageCount` / `fillForm` 的实际使用）
- Modify: `tests/test_common.js`

- [ ] **Step 1: 用通用助手替换重复逻辑**

- 7 个 `xxxTotalPages` computed 删除，模板改用 `pageCount(emp)` 等。
- 6 个 `submitXForm` 的 fetch/错误处理改为 `saveEntity(...)`，保留各自校验。
- 6 个 `openXForm` 改为 `fillForm(state, record, 默认表单)`。
- 4 个 `loadX` 与 4 个 `exportX` 共用 `attendanceFilters()` / `salaryFilters()` / `candidateFilters()` / `employeeFilters()` + `buildQuery`。
- `attStatusText` / `salStatusText` / `candStatusText` 删除，模板改用 `pmsStatusText(...)`。
- `renderDashCharts` 拆为 `initChart`、`renderDeptChart`、`renderAttendanceChart`、`renderCandidateChart`，每个方法不超过 20 行。
- `logout` 方法改名 `handleLogout`，避免遮蔽 `common.js` 的全局 `logout`。

- [ ] **Step 2: 运行前端单测**

Run: `node tests/test_common.js`
Expected: PASS。

- [ ] **Step 3: 浏览器 E2E 回归**

覆盖登录、工作台、员工/部门/职位/考勤/薪资/招聘/账号 CRUD、四个导出下载、通知面板、个人中心。
Expected: 无 JS 错误；导出文件落盘且含中文表头；通知未读数与已读/删除正常。

- [ ] **Step 4: 提交**

```powershell
git add -A
git commit -m "refactor(frontend): remove duplicated crud/page/chart logic"
```

---

### Task 7: 命名清理（消除神秘缩写）

**Files:**
- Modify: `backend/src/main/java/com/example/pms/**`（`pp` → `pageParam`，`sb` → `builder`）
- Modify: `index.html`（状态键重命名）

**重命名映射（仅整词匹配）：**
- `emp` → `employee`；`empOptions` → `employeeOptions`
- `dept` → `department`；`deptOptions` → `departmentOptions`
- `att` → `attendance`
- `pos` → `position`；`posOptions` → `positionOptions`
- `sal` → `salary`
- `cand` → `candidate`
- `dash` → `dashboard`
- `set` → `userAdmin`
- `qs` → `queryString`

- [ ] **Step 1: 后端重命名并构建**

Run: `mvn -q test`；`mvn -q -DskipTests package`
Expected: 通过。

- [ ] **Step 2: 前端整词重命名**

使用带词边界的正则替换，避免误伤 `employeeKeyword`、`position`、`salary`、`reset`、`offset` 等；改完逐项检查模板与脚本引用一致。

- [ ] **Step 3: E2E 回归**

Run: 浏览器全流程脚本
Expected: 所有菜单与表单正常，无 `undefined` 报错。

- [ ] **Step 4: 提交**

```powershell
git add -A
git commit -m "refactor: replace ambiguous abbreviations with descriptive names"
```

---

### Task 8: 中文注释与可读性复查

**Files:**
- Modify: 本次重构涉及的 Java/JS/HTML 文件

- [ ] **Step 1: 给关键节点补中文注释**

仅补“为什么”类注释：JWT 401 响应、CSV BOM 兼容 Excel、通知按用户扇出的原因、转正状态机、前端 `fetch+blob` 带鉴权下载、通用 CRUD 助手的 state 契约、查询对象复用分页归一化。

- [ ] **Step 2: 复查注释与命名**

删除解释“做什么”的冗余注释；确认没有新增魔法值；确认函数长度与参数列表符合规则。

- [ ] **Step 3: 提交**

```powershell
git add -A
git commit -m "docs: add necessary chinese comments for non-obvious logic"
```

---

### Task 9: 全量验证与交付文档

**Files:**
- Create: `测试报告.md`
- Modify: `验收说明.md`（补充重构说明与测试入口）
- Create（用户确认测试报告后）: `使用说明书.md`

- [ ] **Step 1: 后端全量测试与打包**

Run: `mvn -q test`；`mvn -q -DskipTests package`
Expected: 全部通过。

- [ ] **Step 2: 启动服务并做接口冒烟**

检查 3306 / 8081 / 8765；登录、四个列表、四个导出、转正、通知未读/已读/删除、个人资料。
Expected: 全部 200；CSV 带 BOM；通知状态正确。

- [ ] **Step 3: 浏览器全量 E2E**

覆盖 8 个菜单 + 通知 + 个人中心 + 导出下载 + 转正流程。
Expected: 零 JS 错误，关键截图留证后清理。

- [ ] **Step 4: 写 `测试报告.md`**

必须包含：对话上下文（用户要求按 `User_rules.md` 优化）、重构范围、测试环境、全部测试用例表（编号/模块/用例/预期/结果）、命令与结果摘要、未覆盖项与风险。

- [ ] **Step 5: 询问用户是否补充测试用例**

按规则在报告后询问；用户确认后再生成 `使用说明书.md` 与最佳实践。

- [ ] **Step 6: 提交**

```powershell
git add -A
git commit -m "test: add regression report and update acceptance notes"
```

---

## 自检

- 规格覆盖：硬编码（Task 2/5）、重复代码（Task 4/6）、过长函数（Task 4/6）、过长参数（Task 3）、神秘命名（Task 7）、注释（Task 8）、测试与报告（Task 4/5/9）、版本控制（Task 1）、数据库不动（全局约束）。
- 类型一致性：查询对象构造参数、Mapper 签名、Service 签名在 Task 3 内统一；前端助手签名在 Task 5 定义、Task 6 使用。
- 风险控制：每个任务独立提交；Task 3/6/7 后必须构建 + 接口/E2E 回归；任何一步失败先回滚该任务提交再评估。
