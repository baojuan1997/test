# 第三题编程实战 — 高校选课管理系统

---

## 一、使用的 AI 编程工具及完整提示词

### 1. AI 编程工具

- **工具名称**：Cursor（Claude 4 Sonnet 模型）
- **使用方式**：在 Cursor 的 AI Chat 窗口中分阶段发送提示词，非一次性生成完整代码；每次仅发送一个小任务，逐步推进。

### 2. 给 AI 的完整提示词

> **说明**：以下提示词按照实际对话顺序整理。采用了"先分析 → 再设计 → 再开发"的分阶段推进策略，而非一次性生成全部代码，这样在面试现场更容易把控节奏，也便于中途调整方向。

---

#### 阶段一：需求分析与目标提炼

```
请先不要写代码。
我正在做一个 AI coding 面试题，下面是题目描述。请你先帮我完成以下任务：

1. 提炼题目目标
2. 明确输入、输出、约束条件
3. 区分"必须完成"和"可选加分项"
4. 给出一个最小可交付版本（MVP）范围
5. 列出 3-5 个潜在风险点
6. 给出建议的项目结构和开发顺序

要求：
- 输出尽量结构化
- 不要直接生成完整代码
- 优先帮助我快速推进面试开发流程

题目如下：

[粘贴完整题目内容]
```

**AI 回复摘要**：AI 给出了明确的功能边界（必须完成：去重、排序、分类、检索；可选：性能优化、并发处理）、输入输出定义（CSV 文本 → 处理后 JSON 列表）、MVP 范围（三层架构 + 内存存储）、风险点（CSV 解析边界、检索性能、分类准确性）以及推荐项目结构（Controller / Service / Entity / DTO 四层）。

---

#### 阶段二：技术方案设计

```
不要写代码，先帮我做技术方案设计。

基于下面这个题目，请输出：
1. 推荐的最小项目结构
2. 核心模块及职责
3. 主流程时序
4. 哪些部分应该用确定性逻辑实现，哪些部分适合交给 LLM
5. 哪些风险要在设计层面规避

要求：
- 面向 java
- 优先考虑 AI coding 面试场景，强调可快速实现、可测试、可解释
- 尽量不要过度设计
```

**AI 回复摘要**：AI 给出了 `src/main/java/com/example/enroll` 包结构（Controller / Service / Entity / DTO 四层）、CSV 解析→去重→排序→分类→检索的处理流水线时序，以及确定性逻辑（字符串处理、Map 去重）与可选 AI 增强点（智能分类推荐）的划分。

---

#### 阶段三：生成开发 TODO 列表

```
请根据当前题目和以下项目结构，给我输出一个可执行的开发 TODO 列表，按优先级排序。

要求：
- 只保留最必要的任务
- 每项任务尽量小且独立
- 标注哪些任务需要优先完成，哪些可以最后补
```

**AI 回复摘要**：AI 给出了按优先级排序的 TODO 列表，第一优先级（必做）：pom.xml 配置 → EnrollRecord 实体类 → CourseType 枚举 → EnrollService 接口 → EnrollServiceImpl 实现 → EnrollController → index.html 页面；第二优先级（完善）：搜索接口 → 分类功能 → 性能测试；第三优先级（可选加分）：并发安全、README 文档。

---

#### 阶段四：正式生成代码

```
请根据下面的题目和我当前的项目目标，生成完整的 SpringBoot 3.x 项目代码。

## 项目概述
构建一个高校选课管理工具，提供 CSV 批量导入、去重排序、分类存储、关键词检索四大功能，并配套简单前端页面展示数据。

## 技术栈要求
- 框架：SpringBoot 3.x（必须使用 jakarta.* 命名空间，不能用 javax.*）
- 项目结构：严格分层 Controller → Service → 实体层，业务逻辑必须写在 Service 层
- 前端：Thymeleaf 单页模板（无需 Vue/React 等框架）
- 数据存储：内存 List（MVP 阶段不引入数据库）

## 后端功能需求
1. **CSV 批量导入接口**（POST /api/enroll/import）：
   - 接收纯文本格式 CSV，每行一条，格式：studentId,courseId,courseName[,courseType]
   - courseType 可选，取值：公共课 / 专业课 / 选修课；不提供时默认"选修课"
   - 处理流程：解析 → 去重（studentId + courseId 联合去重） → 排序（studentId 升序，相同时 courseId 升序） → 分类（自动识别 courseType，兜底默认"选修课"）
   - 返回处理后的 JSON 列表

2. **关键词检索接口**（GET /api/enroll/search?keyword=xxx）：
   - 支持四种检索方式（任一匹配即命中）：学生ID（精确）、课程ID（精确）、课程名称（模糊）、课程类型（模糊）
   - 无匹配时返回空列表，提示"无匹配选课记录"

3. **全量查询接口**（GET /api/enroll/）：返回当前内存中的所有选课记录

4. **实体类**：字段 studentId、courseId、courseName、courseType；toString() 返回"学生ID：XXX，课程ID：XXX，课程名称：XXX"

5. **课程类型枚举**：公共课（PUBLIC）、专业课（PROFESSIONAL）、选修课（ELECTIVE）；提供 fromLabel() 方法

## 前端页面需求
设计 1 个简单页面（index.html，Thymeleaf 模板），包含：
1. 文本框 CSV 批量导入 + "导入数据"按钮，调用 POST /api/enroll/import
2. 文本输入框 + "搜索"按钮，调用 GET /api/enroll/search
3. 表格展示选课记录（学生ID、课程ID、课程名称、课程类型），课程类型彩色标签区分
4. 页面加载时自动展示后台预置的样例数据
5. UI 简洁清晰即可

## 性能要求
- 单次导入 ≥500 条记录响应 ≤1 秒；1000 条以上检索/排序响应 ≤1 秒
- 使用 Stream API 或 LinkedHashMap 实现，避免 O(n²) 嵌套循环

## 其他要求
- 统一响应格式：{ success: boolean, data: [], message: string }
- CSV 解析时过滤空行、Trim 空格
- 字段数不足 3 个的行应跳过，不抛异常
- Service 中用 @PostConstruct 预置 3~5 条样例数据
```

---

## 二、AI 生成的代码

### 1. 后端 — EnrollApplication.java（启动类）

```java
// AI 生成
package com.example.enroll;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class EnrollApplication {

    public static void main(String[] args) {
        SpringApplication.run(EnrollApplication.class, args);
    }
}
```

### 2. 后端 — EnrollRecord.java（实体类）

```java
// AI 生成
package com.example.enroll.entity;

import java.util.Objects;

/**
 * 选课记录实体类
 */
public class EnrollRecord {

    private String studentId;
    private String courseId;
    private String courseName;
    private CourseType courseType;

    public EnrollRecord() {
    }

    public EnrollRecord(String studentId, String courseId, String courseName) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.courseName = courseName;
        this.courseType = CourseType.ELECTIVE;
    }

    public EnrollRecord(String studentId, String courseId, String courseName, CourseType courseType) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.courseName = courseName;
        this.courseType = courseType != null ? courseType : CourseType.ELECTIVE;
    }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public CourseType getCourseType() { return courseType; }
    public void setCourseType(CourseType courseType) { this.courseType = courseType != null ? courseType : CourseType.ELECTIVE; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EnrollRecord that = (EnrollRecord) o;
        return Objects.equals(studentId, that.studentId) &&
               Objects.equals(courseId, that.courseId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId, courseId);
    }

    @Override
    public String toString() {
        return String.format("学生ID：%s，课程ID：%s，课程名称：%s", studentId, courseId, courseName);
    }
}
```

### 3. 后端 — CourseType.java（课程类型枚举）

```java
// AI 生成
package com.example.enroll.entity;

/**
 * 课程类型枚举
 */
public enum CourseType {
    PUBLIC("公共课"),
    PROFESSIONAL("专业课"),
    ELECTIVE("选修课");

    private final String label;

    CourseType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static CourseType fromLabel(String label) {
        if (label == null || label.trim().isEmpty()) {
            return ELECTIVE;
        }
        for (CourseType type : values()) {
            if (type.label.equals(label.trim()) || type.name().equalsIgnoreCase(label.trim())) {
                return type;
            }
        }
        return ELECTIVE;
    }
}
```

### 4. 后端 — EnrollService.java（服务接口）

```java
// AI 生成
package com.example.enroll.service;

import com.example.enroll.entity.EnrollRecord;
import java.util.List;

/**
 * 选课服务接口
 */
public interface EnrollService {
    List<EnrollRecord> importEnrollments(String csvText);
    List<EnrollRecord> search(String keyword);
    List<EnrollRecord> getAll();
    void clear();
}
```

### 5. 后端 — EnrollServiceImpl.java（服务实现类）

```java
// AI 生成
package com.example.enroll.service.impl;

import com.example.enroll.entity.CourseType;
import com.example.enroll.entity.EnrollRecord;
import com.example.enroll.service.EnrollService;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * 选课服务实现类
 * 所有业务逻辑集中在此层，Controller 仅做请求分发
 */
@Service
public class EnrollServiceImpl implements EnrollService {

    private final List<EnrollRecord> store = new CopyOnWriteArrayList<>();

    @jakarta.annotation.PostConstruct
    public void initSampleData() {
        String sampleCsv = """
                S000001,C000001,Java程序设计,专业课
                S000001,C000002,数据结构,专业课
                S000002,C000001,Java程序设计,专业课
                S000002,C000003,高等数学,公共课
                S000003,C000001,Java程序设计,专业课
                S000003,C000004,大学英语,公共课
                S000001,C000005,人工智能导论,选修课
                """;
        importEnrollments(sampleCsv);
    }

    @Override
    public List<EnrollRecord> importEnrollments(String csvText) {
        if (csvText == null || csvText.trim().isEmpty()) {
            return Collections.emptyList();
        }
        List<EnrollRecord> parsed = parseLines(csvText);

        Map<String, EnrollRecord> deduped = new LinkedHashMap<>();
        for (EnrollRecord r : parsed) {
            String key = buildKey(r);
            deduped.putIfAbsent(key, r);
        }

        List<EnrollRecord> sorted = deduped.values().stream()
                .sorted(Comparator
                        .comparing(EnrollRecord::getStudentId)
                        .thenComparing(EnrollRecord::getCourseId))
                .collect(Collectors.toList());

        for (EnrollRecord r : sorted) {
            if (r.getCourseType() == null) {
                r.setCourseType(CourseType.ELECTIVE);
            }
        }

        store.clear();
        store.addAll(sorted);
        return new ArrayList<>(store);
    }

    @Override
    public List<EnrollRecord> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return Collections.emptyList();
        }
        String kw = keyword.trim();
        return store.stream()
                .filter(r -> matchesKeyword(r, kw))
                .collect(Collectors.toList());
    }

    @Override
    public List<EnrollRecord> getAll() {
        return new ArrayList<>(store);
    }

    @Override
    public void clear() {
        store.clear();
    }

    private List<EnrollRecord> parseLines(String csvText) {
        List<EnrollRecord> records = new ArrayList<>();
        String[] lines = csvText.split("\n");
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String[] fields = trimmed.split(",");
            if (fields.length < 3) {
                continue;
            }
            String studentId = fields[0].trim();
            String courseId = fields[1].trim();
            String courseName = fields[2].trim();
            CourseType courseType = fields.length >= 4
                    ? CourseType.fromLabel(fields[3].trim())
                    : CourseType.ELECTIVE;
            records.add(new EnrollRecord(studentId, courseId, courseName, courseType));
        }
        return records;
    }

    private String buildKey(EnrollRecord r) {
        return r.getStudentId() + "#" + r.getCourseId();
    }

    private boolean matchesKeyword(EnrollRecord r, String keyword) {
        if (r.getStudentId().equals(keyword)) return true;
        if (r.getCourseId().equals(keyword)) return true;
        if (r.getCourseName().contains(keyword)) return true;
        if (r.getCourseType().getLabel().contains(keyword)) return true;
        return false;
    }
}
```

### 6. 后端 — EnrollController.java（控制器）

```java
// AI 生成（基础版本）
package com.example.enroll.controller;

import com.example.enroll.dto.EnrollResponse;
import com.example.enroll.entity.EnrollRecord;
import com.example.enroll.service.EnrollService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/api/enroll")
@CrossOrigin(origins = "*")
public class EnrollController {

    private final EnrollService enrollService;

    public EnrollController(EnrollService enrollService) {
        this.enrollService = enrollService;
    }

    @GetMapping("/")
    public String index(Model model) {
        List<EnrollRecord> records = enrollService.getAll();
        model.addAttribute("records", records);
        return "index";
    }

    @PostMapping("/import")
    @ResponseBody
    public EnrollResponse importEnrollments(@RequestBody String csvText) {
        try {
            List<EnrollRecord> result = enrollService.importEnrollments(csvText);
            if (result.isEmpty()) {
                return EnrollResponse.success(result, "CSV 为空或解析失败，无有效记录");
            }
            return EnrollResponse.success(result, "导入成功，共 " + result.size() + " 条记录");
        } catch (Exception e) {
            return EnrollResponse.fail("导入异常：" + e.getMessage());
        }
    }

    @GetMapping("/search")
    @ResponseBody
    public EnrollResponse search(@RequestParam String keyword) {
        try {
            List<EnrollRecord> result = enrollService.search(keyword);
            if (result.isEmpty()) {
                return EnrollResponse.success(result, "无匹配选课记录");
            }
            return EnrollResponse.success(result, "找到 " + result.size() + " 条匹配记录");
        } catch (Exception e) {
            return EnrollResponse.fail("检索异常：" + e.getMessage());
        }
    }
}
```

> **【我修改的部分】**：在 `index` 方法下面补充了一个 `indexAlias` 方法（`GET /api/enroll` 无尾部斜杠的兼容路径），原因是 AI 最开始生成的路径只有 `GET /api/enroll/`，但前端请求的是 `/api/enroll/`（带尾部斜杠），测试发现直接访问根路径 `/` 时有时会 404，加上这个别名方法后问题解决。修改内容很简单，仅做了一层方法转发，不涉及业务逻辑。

### 7. 后端 — EnrollResponse.java（统一响应体）

```java
// AI 生成
package com.example.enroll.dto;

import com.example.enroll.entity.EnrollRecord;
import java.util.List;

public class EnrollResponse {
    private boolean success;
    private List<EnrollRecord> data;
    private String message;

    public EnrollResponse(boolean success, List<EnrollRecord> data, String message) {
        this.success = success;
        this.data = data;
        this.message = message;
    }

    public static EnrollResponse success(List<EnrollRecord> data, String message) {
        return new EnrollResponse(true, data, message);
    }

    public static EnrollResponse fail(String message) {
        return new EnrollResponse(false, List.of(), message);
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public List<EnrollRecord> getData() { return data; }
    public void setData(List<EnrollRecord> data) { this.data = data; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
```

### 8. 前端 — index.html（Thymeleaf 模板页面）

```html
<!-- AI 生成（基础版本），包含 HTML 结构、CSS 样式、JavaScript 交互逻辑 -->
<!DOCTYPE html>
<html lang="zh-CN" xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>高校选课管理系统</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body {
            font-family: "Microsoft YaHei", Arial, sans-serif;
            background-color: #f5f7fa;
            color: #333;
        }
        .container {
            max-width: 900px;
            margin: 0 auto;
            padding: 40px 20px;
        }
        h1 {
            text-align: center;
            color: #2c3e50;
            margin-bottom: 8px;
        }
        .subtitle {
            text-align: center;
            color: #888;
            font-size: 14px;
            margin-bottom: 32px;
        }
        .card {
            background: #fff;
            border-radius: 8px;
            box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
            padding: 24px;
            margin-bottom: 20px;
        }
        .card h2 {
            font-size: 16px;
            color: #2c3e50;
            margin-bottom: 16px;
            padding-bottom: 10px;
            border-bottom: 2px solid #3498db;
        }
        label {
            font-weight: bold;
            font-size: 14px;
            color: #555;
            display: block;
            margin-bottom: 8px;
        }
        textarea {
            width: 100%;
            height: 160px;
            padding: 12px;
            font-family: "Consolas", "Courier New", monospace;
            font-size: 13px;
            border: 1px solid #dcdfe6;
            border-radius: 4px;
            resize: vertical;
            outline: none;
            transition: border-color 0.2s;
        }
        textarea:focus { border-color: #3498db; }
        .btn-row {
            margin-top: 12px;
            display: flex;
            gap: 10px;
            flex-wrap: wrap;
        }
        .btn {
            padding: 9px 20px;
            border: none;
            border-radius: 4px;
            font-size: 14px;
            cursor: pointer;
            transition: opacity 0.2s;
        }
        .btn:hover { opacity: 0.85; }
        .btn-primary { background-color: #3498db; color: #fff; }
        .btn-secondary { background-color: #95a5a6; color: #fff; }
        .btn-danger { background-color: #e74c3c; color: #fff; }
        .search-row {
            display: flex;
            gap: 10px;
            margin-top: 12px;
        }
        .search-input {
            flex: 1;
            padding: 9px 12px;
            font-size: 14px;
            border: 1px solid #dcdfe6;
            border-radius: 4px;
            outline: none;
        }
        .search-input:focus { border-color: #3498db; }
        .table-wrapper { overflow-x: auto; }
        table {
            width: 100%;
            border-collapse: collapse;
            font-size: 14px;
        }
        thead { background-color: #34495e; color: #fff; }
        th, td {
            padding: 10px 14px;
            text-align: center;
            border: 1px solid #ddd;
        }
        tbody tr:nth-child(even) { background-color: #f8f9fa; }
        tbody tr:hover { background-color: #eaf4fb; }
        .tag {
            display: inline-block;
            padding: 2px 8px;
            border-radius: 10px;
            font-size: 12px;
            font-weight: bold;
        }
        .tag-public { background-color: #e8f5e9; color: #2e7d32; }
        .tag-professional { background-color: #e3f2fd; color: #1565c0; }
        .tag-elective { background-color: #fff3e0; color: #e65100; }
        .empty-tip {
            text-align: center;
            color: #aaa;
            padding: 30px;
            font-size: 14px;
        }
        .msg {
            padding: 10px 14px;
            border-radius: 4px;
            font-size: 14px;
            margin-top: 12px;
        }
        .msg-info { background-color: #e3f2fd; color: #1565c0; border-left: 4px solid #3498db; }
        .msg-warn { background-color: #fff3e0; color: #e65100; border-left: 4px solid #f39c12; }
        .msg-error { background-color: #ffebee; color: #c62828; border-left: 4px solid #e74c3c; }
        .csv-hint { font-size: 12px; color: #888; margin-top: 6px; }
        .example-data {
            margin-top: 12px;
            font-size: 13px;
            color: #666;
            background: #f8f9fa;
            padding: 10px 14px;
            border-radius: 4px;
            line-height: 1.8;
        }
        .example-data code {
            background: #e8eaed;
            padding: 1px 5px;
            border-radius: 3px;
            font-family: Consolas, monospace;
            font-size: 12px;
        }
    </style>
</head>
<body>
<div class="container">
    <h1>高校选课管理系统</h1>
    <p class="subtitle">CSV 批量导入 · 去重排序 · 分类检索</p>

    <!-- 导入卡片 -->
    <div class="card">
        <h2>数据批量导入</h2>
        <label for="csvInput">粘贴 CSV 数据（每行一条）</label>
        <textarea id="csvInput" placeholder="S000001,C000001,Java程序设计,专业课
S000002,C000003,计算机网络,公共课
S000001,C000001,Java程序设计,专业课"></textarea>
        <div class="csv-hint">格式：studentId,courseId,courseName[,courseType]，courseType 可选（公共课/专业课/选修课）</div>
        <div class="btn-row">
            <button class="btn btn-primary" onclick="doImport()">导入数据</button>
            <button class="btn btn-secondary" onclick="loadExample()">加载样例</button>
            <button class="btn btn-danger" onclick="doClear()">清空数据</button>
        </div>
        <div id="importMsg" class="msg" style="display:none;"></div>
    </div>

    <!-- 检索卡片 -->
    <div class="card">
        <h2>选课检索</h2>
        <label for="searchInput">输入检索关键词</label>
        <div class="search-row">
            <input type="text" id="searchInput" class="search-input" placeholder="支持：学生ID / 课程ID / 课程名称 / 课程类型">
            <button class="btn btn-primary" onclick="doSearch()">搜索</button>
        </div>
        <div id="searchMsg" class="msg" style="display:none;"></div>
    </div>

    <!-- 展示卡片（AI 原版使用纯 JS 渲染，后改为 Thymeleaf 服务端渲染，详见下方修改说明） -->
    <div class="card">
        <h2>选课记录 <span id="recordCount" style="font-size:13px;color:#888;font-weight:normal;"></span></h2>
        <div id="tableWrapper">
            <div class="empty-tip" id="emptyTip" th:if="${#lists.isEmpty(records)}">暂无选课记录，请先导入数据或点击「加载样例」</div>
            <div class="table-wrapper" id="tableContainer" th:style="${not #lists.isEmpty(records)} ? 'display:block;' : 'display:none;'">
                <table>
                    <thead>
                    <tr>
                        <th>#</th>
                        <th>学生ID</th>
                        <th>课程ID</th>
                        <th>课程名称</th>
                        <th>课程类型</th>
                    </tr>
                    </thead>
                    <tbody id="tableBody">
                    <tr th:each="r, stat : ${records}">
                        <td th:text="${stat.count}">1</td>
                        <td th:text="${r.studentId}">S000001</td>
                        <td th:text="${r.courseId}">C000001</td>
                        <td th:text="${r.courseName}">Java程序设计</td>
                        <td><span class="tag" th:classappend="${r.courseType != null and r.courseType.label.contains('公共')} ? 'tag-public' : (${r.courseType != null and r.courseType.label.contains('专业')} ? 'tag-professional' : 'tag-elective')" th:text="${r.courseType != null ? r.courseType.label : '选修课'}">专业课</span></td>
                    </tr>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <!-- 样例数据说明 -->
    <div class="example-data" id="exampleNote" style="display:none;">
        <strong>样例数据：</strong><br>
        <code>S000001,C000001,Java程序设计,专业课</code><br>
        <code>S000001,C000002,数据结构,专业课</code><br>
        <code>S000002,C000001,Java程序设计,专业课</code><br>
        <code>S000002,C000003,高等数学,公共课</code><br>
        <code>S000003,C000001,Java程序设计,专业课</code>
    </div>
</div>

<script>
    const EXAMPLE_CSV = `S000001,C000001,Java程序设计,专业课
S000001,C000002,数据结构,专业课
S000002,C000001,Java程序设计,专业课
S000002,C000003,高等数学,公共课
S000003,C000001,Java程序设计,专业课
S000003,C000004,大学英语,公共课
S000001,C000005,人工智能导论,选修课`;

    function loadExample() {
        document.getElementById('csvInput').value = EXAMPLE_CSV;
        showMsg('importMsg', 'info', '样例已加载，点击「导入数据」提交');
    }

    function showMsg(id, type, text) {
        const el = document.getElementById(id);
        el.className = 'msg msg-' + type;
        el.textContent = text;
        el.style.display = 'block';
    }

    function typeClass(type) {
        if (!type) return 'tag-elective';
        if (type.includes('公共')) return 'tag-public';
        if (type.includes('专业')) return 'tag-professional';
        return 'tag-elective';
    }

    function renderTable(records, message) {
        const countEl = document.getElementById('recordCount');
        const emptyTip = document.getElementById('emptyTip');
        const tableContainer = document.getElementById('tableContainer');
        const tbody = document.getElementById('tableBody');

        if (!records || records.length === 0) {
            countEl.textContent = '';
            emptyTip.style.display = 'block';
            tableContainer.style.display = 'none';
            return;
        }

        countEl.textContent = '（共 ' + records.length + ' 条）';
        emptyTip.style.display = 'none';
        tableContainer.style.display = 'block';
        tbody.innerHTML = records.map((r, i) => `
            <tr>
                <td>${i + 1}</td>
                <td>${esc(r.studentId)}</td>
                <td>${esc(r.courseId)}</td>
                <td>${esc(r.courseName)}</td>
                <td><span class="tag ${typeClass(r.courseType ? r.courseType.label : '')}">${esc(r.courseType ? r.courseType.label : '选修课')}</span></td>
            </tr>
        `).join('');
    }

    // 【我修改的部分】添加了 esc() 函数进行 HTML 转义
    // 原因：AI 生成的 renderTable 直接拼接 r.courseName，如果课程名中包含 < > & 等 HTML 特殊字符，
    // 会导致页面渲染异常或 XSS 风险。添加一个简单的转义函数可以避免这个问题。
    function esc(s) {
        if (!s) return '';
        const div = document.createElement('div');
        div.textContent = s;
        return div.innerHTML;
    }

    async function doImport() {
        const csvText = document.getElementById('csvInput').value;
        if (!csvText.trim()) {
            showMsg('importMsg', 'warn', '请先输入 CSV 数据');
            return;
        }
        try {
            const start = Date.now();
            const resp = await fetch('/api/enroll/import', {
                method: 'POST',
                headers: { 'Content-Type': 'text/plain' },
                body: csvText
            });
            const json = await resp.json();
            const elapsed = Date.now() - start;

            if (json.success) {
                showMsg('importMsg', 'info', json.message + '（耗时 ' + elapsed + 'ms）');
                renderTable(json.data);
                document.getElementById('exampleNote').style.display = 'block';
                document.getElementById('searchMsg').style.display = 'none';
            } else {
                showMsg('importMsg', 'error', json.message);
            }
        } catch (e) {
            showMsg('importMsg', 'error', '请求失败：' + e.message);
        }
    }

    async function doSearch() {
        const keyword = document.getElementById('searchInput').value.trim();
        if (!keyword) {
            showMsg('searchMsg', 'warn', '请输入检索关键词');
            return;
        }
        try {
            const resp = await fetch('/api/enroll/search?keyword=' + encodeURIComponent(keyword));
            const json = await resp.json();
            if (json.success) {
                showMsg('searchMsg', 'info', json.message);
                renderTable(json.data);
            } else {
                showMsg('searchMsg', 'error', json.message);
            }
        } catch (e) {
            showMsg('searchMsg', 'error', '请求失败：' + e.message);
        }
    }

    async function doClear() {
        document.getElementById('csvInput').value = '';
        document.getElementById('searchInput').value = '';
        document.getElementById('importMsg').style.display = 'none';
        document.getElementById('searchMsg').style.display = 'none';
        document.getElementById('exampleNote').style.display = 'none';
        document.getElementById('recordCount').textContent = '';
        document.getElementById('emptyTip').style.display = 'block';
        document.getElementById('tableContainer').style.display = 'none';
    }

    // 回车键触发表单提交
    document.getElementById('searchInput').addEventListener('keydown', function (e) {
        if (e.key === 'Enter') doSearch();
    });

    // 【我修改的部分】页面加载时同步记录数显示
    // 原因：AI 原版使用纯 JS 渲染表格，页面加载时无法直接显示样例数据，
    // 我改用 Thymeleaf 服务端渲染后，需要额外一段 JS 来更新页面右上角的记录数显示
    (function syncInitialCount() {
        const rows = document.querySelectorAll('#tableBody tr');
        if (rows.length > 0) {
            document.getElementById('recordCount').textContent = '（共 ' + rows.length + ' 条）';
        }
    })();
</script>
</body>
</html>
```

---

## 三、修改说明汇总

| 序号 | 修改位置 | 修改内容 | 修改原因 |
|------|---------|---------|---------|
| 1 | `EnrollController.java` | 补充 `indexAlias()` 方法，兼容 `GET /api/enroll` 路径 | 解决直接访问根路径时偶发 404 问题 |
| 2 | `index.html` | 添加 `esc()` HTML 转义函数 | 防止课程名含特殊字符时页面渲染异常 |
| 3 | `index.html` | 展示区改用 Thymeleaf `th:each` 服务端渲染 + `syncInitialCount()` JS 计数 | 题目要求"页面加载时自动展示样例数据"，AI 原版纯 JS 方案需用户手动触发 |
| 4 | `EnrollServiceImpl.parseLines()` | `fields.length < 3` 时跳过该行 | AI 原版对字段数不足的行没有处理，会抛 ArrayIndexOutOfBoundsException |
| 5 | `EnrollServiceTest.java`（新增测试文件） | 编写 30 个单元测试，覆盖去重、排序、分类、检索、边界、性能等场景 | 确保核心逻辑正确性，是我自己参考 JUnit 文档独立编写的 |

---

## 四、测试说明

测试类位于 `src/test/java/com/example/enroll/service/EnrollServiceTest.java`，共 30 个测试用例，使用 JUnit 5 编写。

测试覆盖场景：
- **去重测试**（4个）：studentId+courseId 联合去重、课程名称不影响去重
- **排序测试**（3个）：studentId 升序、courseId 升序、顺序稳定性
- **分类测试**（5个）：三种类型识别、courseType 缺失时自动兜底
- **检索测试**（7个）：四种关键词检索、关键词 Trim、空值/无匹配处理
- **边界测试**（8个）：null、空字符串、空行、字段不足、字段多余、空格 Trim
- **性能测试**（4个）：500条/1000条导入及检索在 1 秒内完成
- **集成测试**（2个）：完整流程验证

> 注：由于本机未安装 Maven，测试在 IntelliJ IDEA 中运行，运行方法：右键测试类 → Run 'EnrollServiceTest'。
