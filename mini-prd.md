# 高校选课管理系统 — Mini PRD

## Goal
构建一个 SpringBoot 3.x 选课管理工具，提供 CSV 批量导入、去重排序、分类存储、关键词检索四大功能，并配套简单前端页面展示数据。

---

## Input

- **CSV 文本**：文本框输入，每行一条，格式 `studentId,courseId,courseName,courseType`  
  示例：`S000001,C000001,Java程序设计,专业课`
- **检索关键词**：查询参数，类型为学生ID / 课程ID / 课程名称 / 课程类型（四选一）

---

## Output

- **导入接口**：返回去重+排序+分类后的 JSON 列表，同时页面展示该列表
- **检索接口**：命中则返回匹配记录；无匹配返回提示 `"无匹配选课记录"`
- **格式**：每条记录输出 `学生ID：XXX，课程ID：XXX，课程名称：XXX`

---

## MVP Scope

| 优先级 | 内容 |
|--------|------|
| P0 | Java 去重排序核心逻辑（studentId+courseId 去重，先 studentId 再 courseId 升序） |
| P0 | SpringBoot 后端三层：Entity / Service / Controller |
| P0 | CSV 文本批量导入接口，≥500条/次，响应≤1s |
| P0 | 四种关键词检索接口 + 无结果提示 |
| P1 | 按 courseType 分类存储（手动标注，自动识别兜底） |
| P1 | 前端单页：CSV 文本框导入 + 处理结果展示 + 样例初始数据 |
| P2 | 1000条以上性能验证（响应≤1s） |

---

## Risks

1. **CSV 解析失败**：空行、多余空格、末尾逗号导致解析异常 → Service 层做 Trim + 空行过滤
2. **分类兜底**：CSV 未提供 courseType 时需设默认值（如"选修课"），避免 null
3. **AI 代码兼容性**：需核查 AI 输出是否使用 `jakarta.*`（SpringBoot 3.x）而非旧版 `javax.*`
4. **并发超卖**：开学选课高峰期热门课程超容量 → 数据库唯一索引 + 乐观锁
5. **检索漏命中**：课程名含空格，`LIKE` 查询需用 `%keyword%` 双模糊匹配

---

## Acceptance Criteria

- [ ] `studentId+courseId` 完全一致的记录只保留一条
- [ ] 结果按 studentId 升序，studentId 相同时按 courseId 升序
- [ ] CSV 单次导入 ≥500 条，响应时间 ≤1s
- [ ] 四种关键词（学生ID/课程ID/课程名称/课程类型）均可检索，无结果时返回明确提示
- [ ] 前端页面加载即展示样例数据，输入 CSV 并提交后回显处理结果
- [ ] 后端严格 Controller → Service → Entity 分层，禁止业务逻辑写在 Controller
- [ ] SpringBoot 版本为 3.x，使用 jakarta 命名空间
