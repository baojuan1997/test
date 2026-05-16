# 开发 TODO（按优先级排序）

## P0 — 核心可交付，最小可用版本

- [ ] **创建 Maven 项目，配置 pom.xml**（SpringBoot 3.x、Thymeleaf、Web 依赖）
- [ ] **编写 EnrollApplication 启动类**
- [ ] **定义 CourseType 枚举**（公共课 / 专业课 / 选修课，默认选修课）
- [ ] **编写 EnrollRecord 实体类**（studentId、courseId、courseName、courseType）
- [ ] **实现 EnrollService 核心逻辑**（去重 + 排序 + 分类 + 检索，一套方法）
- [ ] **编写 EnrollController**（3 个接口：GET /、POST /api/enroll/import、GET /api/enroll/search）
- [ ] **编写 index.html 单页**（CSV 文本框 + 导入按钮 + 结果表格 + 样例数据）
- [ ] **本地启动验证**：浏览器访问 http://localhost:8080，输入 CSV，点击导入，查看结果

## P1 — 功能补全，面试加分项

- [ ] **CsvParser 工具类**：空行过滤、Trim、字段数不足兜底
- [ ] **EnrollResponse 统一响应体**：{ success, data, message }
- [ ] **Service 单元测试**：覆盖去重、排序、检索、空值边界
- [ ] **前端样式微调**：表格加边框、居中、按钮 hover 效果
- [ ] **性能验证**：生成 1000 条测试数据，计时确认 ≤1s

## P2 — 锦上添花，时间富余再做

- [ ] **application.yml 配置**：自定义端口、banner
- [ ] **全局异常处理**：@ControllerAdvice，返回统一错误响应
- [ ] **日志记录**：@Slf4j，关键步骤打印日志
- [ ] **分类 Tab 切换**：前端按课程类型分组展示

---

## 执行顺序建议

```
第 1 步：pom.xml + 启动类          → 项目跑起来
第 2 步：EnrollRecord + CourseType  → 有数据模型
第 3 步：EnrollServiceImpl           → 核心逻辑，面试必问
第 4 步：EnrollController           → 接口通，流程就通
第 5 步：index.html                  → 页面能看，面试能演示
第 6 步：本地验证                    → 跑通全流程再继续
↓（如果时间够）
第 7 步：CsvParser + 单元测试
第 8 步：性能验证
```
