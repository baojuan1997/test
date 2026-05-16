# 技术方案设计

---

## 1. 推荐的最小项目结构

```
enroll-system/
├── src/main/java/com/example/enroll/
│   ├── EnrollApplication.java              # SpringBoot 启动类
│   ├── controller/
│   │   └── EnrollController.java          # 接收请求，路由分发
│   ├── service/
│   │   ├── EnrollService.java              # 接口定义
│   │   └── impl/
│   │       └── EnrollServiceImpl.java     # 业务逻辑实现
│   ├── repository/                         # 持久化层（可选，MVP可省略）
│   ├── entity/
│   │   ├── EnrollRecord.java               # 选课记录实体（题目给定）
│   │   └── CourseType.java                 # 课程类型枚举（公共课/专业课/选修课）
│   ├── dto/
│   │   ├── EnrollRequest.java              # CSV导入请求包装
│   │   └── EnrollResponse.java             # 统一响应格式
│   └── util/
│       └── CsvParser.java                  # CSV解析工具类
│
├── src/main/resources/
│   ├── application.yml                      # SpringBoot配置
│   └── templates/
│       └── index.html                      # 前端单页（Thymeleaf）
│
├── src/test/java/
│   └── EnrollServiceTest.java              # 单元测试
│
├── pom.xml
└── README.md
```

**说明**：MVP 阶段可省略 `repository/`、`dto/`、`util/` 包，将逻辑直接写在 `EnrollServiceImpl` 中，但 `entity`、`service`、`controller` 三层必须严格分离。

---

## 2. 核心模块及职责

| 模块 | 职责 | 边界 |
|------|------|------|
| `EnrollController` | 接收 HTTP 请求（CSV 文本 / 检索关键词），调用 Service，返回 JSON 或渲染页面 | 仅做请求分发和响应封装，不写任何业务逻辑 |
| `EnrollService` | 定义业务接口（导入/检索/分类），承载所有业务规则：去重键构建、排序逻辑、分类策略、检索匹配 | 唯一业务逻辑所在层 |
| `EnrollRecord` | 数据载体，包含 `studentId`、`courseId`、`courseName`，以及 `courseType`（扩展字段） | 仅存储数据，不含行为 |
| `CourseType` | 枚举类，定义三种课程类型（公共课 PROFESSIONAL / 专业课 CORE / 选修课 ELECTIVE） | 消除硬编码字符串 |
| `CsvParser` | 解析 CSV 文本为空行过滤、Trim，去重失败时抛出明确异常 | 纯工具类，可复用 |
| `index.html` | 单页前端：CSV 文本输入框 + 导入按钮 + 结果表格 + 样例初始数据 | 无后端交互时展示样例数据 |

---

## 3. 主流程时序

### 流程 A：CSV 批量导入

```
用户（文本框粘贴CSV）
  │
  │  POST /api/enroll/import  (body: csvText)
  ▼
EnrollController
  │  验证 csvText 非空
  ▼
EnrollService.importEnrollments(csvText)
  │
  ├─► CsvParser.parseLines(csvText)          # 解析为 List<EnrollRecord>
  │       └─ 过滤空行、Trim空格
  │
  ├─► deduplicate(records)                   # 按 studentId+courseId 去重
  │       └─ LinkedHashMap 保留顺序
  │
  ├─► sortById(records)                      # studentId 升序 → courseId 升序
  │
  ├─► classifyByType(records)                # 识别 courseType，兜底默认"选修课"
  │
  └─► 返回处理后列表
          │
          ▼
      Controller 包装为 Response  (JSON)
          │
          ▼
      前端 JS 接收 JSON，渲染表格
```

### 流程 B：关键词检索

```
用户（输入检索词 → 点击搜索）
  │
  │  GET /api/enroll/search?keyword=xxx
  ▼
EnrollController
  │  提取 keyword 参数
  ▼
EnrollService.search(keyword)
  │
  ├─► 内存列表遍历（当前 MVP 暂存 List）
  │
  ├─► 匹配规则（4 选 1）：
  │       studentId 精确匹配 OR
  │       courseId 精确匹配 OR
  │       courseName LIKE %keyword% OR
  │       courseType LIKE %keyword%
  │
  └─► 命中 → 返回列表 / 未命中 → 返回空列表 + "无匹配选课记录"
          │
          ▼
      Controller 包装响应，前端展示
```

### 流程 C：页面初始加载（样例数据）

```
浏览器  GET /
  │
  ▼
Controller (GET /)
  │
  ├─► 返回 index.html (Thymeleaf 渲染)
  │       嵌入硬编码样例数据（3~5 条）
  │
  ▼
  页面直接展示，无需 AJAX
```

---

## 4. 确定性逻辑 vs LLM 分工

### 确定性逻辑（必须手写，不能交给 LLM）

| 场景 | 原因 | 建议实现 |
|------|------|---------|
| 去重键构建 | 规则明确（studentId + courseId），LLM 生成代码容易出错或冗余 | 直接 `String key = r.getStudentId() + "#" + r.getCourseId()` |
| Comparator 排序 | 两条规则固定，LLM 可能写错升序/降序方向 | `Comparator.comparing(EnrollRecord::getStudentId).thenComparing(EnrollRecord::getCourseId)` |
| CSV 空行过滤 / Trim | 边界情况简单明确，LLM 可能过度设计 | `if (line == null || line.trim().isEmpty()) continue;` |
| Service 层分层约束 | 面试核心考察点，必须自己掌控，体现分层设计理解 | 严格 Controller 只调用 Service，Service 处理所有业务 |
| 性能基线（500条/1s） | 确定性判断，不需要 AI 猜测 | LinkedHashMap + Stream API 单次遍历即可达标 |

### 适合交给 LLM 的部分

| 场景 | 交给 LLM 的价值 |
|------|---------------|
| SpringBoot 项目脚手架（pom.xml 依赖、application.yml 配置） | LLM 熟悉最新版依赖版本，减少查文档时间 |
| Controller 层的 HTTP 路由注解和参数绑定 | 模板化代码，LLM 输出质量稳定 |
| 前端 HTML + CSS + JS 表单提交与表格渲染 | UI 代码量大且重复，LLM 生成效率高 |
| `CourseType` 枚举类定义 | 简单枚举，LLM 一致性高 |
| `@Slf4j` 日志、异常统一封装 | 辅助代码，节省打字时间 |

### 推荐的 AI 提示词框架

```
你是一个资深Java后端工程师，请帮我创建：
1. SpringBoot 3.x（使用 jakarta.* 命名空间）
2. 分层结构：Controller → Service → Entity
3. 禁止在 Controller 中写业务逻辑

需求：
- CSV文本导入接口：接收多行CSV，解析、去重（studentId+courseId）、
  排序（studentId升序+courseId升序），返回处理后列表
- 四种关键词检索：精确匹配studentId/courseId，
  模糊匹配courseName/courseType，未命中返回"无匹配选课记录"
- 课程分类：公共课/专业课/选修课，默认"选修课"

约束：
- 单次≥500条批量导入，响应≤1秒
- 使用 Stream API 或 LinkedHashMap 实现
- 前端用 Thymeleaf 单页，包含CSV文本框导入+表格展示
```

---

## 5. 设计层面规避的风险

### 风险 1：LLM 生成非 SpringBoot 3.x 代码

- **问题**：LLM 默认输出旧版 `javax.servlet` 而非 `jakarta.servlet`
- **规避**：在提示词中强制注明 `SpringBoot 3.x，必须用 jakarta.* 命名空间`
- **自检**：启动后若报 `ClassNotFoundException: javax.servlet`，立即定位为版本问题

### 风险 2：CSV 解析导致 Service 层异常

- **问题**：空行、多余空格、末尾逗号、字段数不足 4 个
- **规避**：在 `CsvParser` 中统一处理，不要散落在 Service 层各处
  ```java
  // 确定性逻辑，自己写
  String[] fields = line.split(",");
  if (fields.length < 3) continue; // 容忍 courseType 缺失
  ```

### 风险 3：并发场景下的数据不一致

- **问题**：多用户同时导入同一 CSV，可能覆盖彼此数据（内存 List 无锁）
- **规避**：MVP 阶段用 `CopyOnWriteArrayList`；生产阶段迁移到数据库 + 乐观锁

### 风险 4：检索结果为空时前端未处理

- **问题**：Service 返回空列表，前端表格消失，用户以为接口挂了
- **规避**：Service 返回统一响应体 `{ success: true, data: [], message: "无匹配选课记录" }`，前端始终渲染表格并展示提示文字

### 风险 5：分类兜底缺失导致 NPE

- **问题**：CSV 未提供 courseType，分类时取到 null
- **规避**：枚举加 `UNKNOWN("选修课")` 作为默认值，分类时 `Optional.ofNullable(type).orElse(UNKNOWN)`

### 风险 6：面试时间失控（过度设计）

- **问题**：为了"完整性"引入 MyBatis、Redis、Spring Security
- **规避**：MVP 阶段：
  - 数据存内存 List（不引入数据库）
  - 不做登录鉴权
  - 不做异常全局处理（抛 RuntimeException 即可）
  - 不做分页

---

## 6. 设计决策汇总

| 决策点 | 选择 | 理由 |
|--------|------|------|
| 数据存储 | 内存 List | MVP 快速实现，500条性能足够 |
| 框架 | SpringBoot 3.x | 题目明确要求 |
| 前端 | Thymeleaf 单页 | 无需构建工具，面试现场可即时演示 |
| CSV 解析 | 自写工具类 | 边界情况简单确定性，LLM 介入成本高 |
| 业务逻辑 | 全部在 Service | 体现分层设计，是面试核心考察点 |
| 性能达标 | LinkedHashMap + Stream | 单次遍历，O(n)，1000条 < 1s |
| 分类识别 | 枚举兜底默认 | 防止 null，避免运行时 NPE |
