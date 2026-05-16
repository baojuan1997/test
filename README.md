# 高校选课管理系统

## Overview

本项目实现了一个面向高校选课场景的基础处理工具，支持 CSV 批量导入、去重排序、课程分类、四种关键词检索，并配套简单前端页面展示数据。核心技术栈为 Java + SpringBoot 3.x，遵循 Controller → Service → Entity 分层架构。

## Features

- **去重**：基于学生 ID + 课程 ID 联合去重，重复记录仅保留一条
- **排序**：先按学生 ID 升序，相同时按课程 ID 升序
- **分类**：按课程类型（公共课 / 专业课 / 选修课）自动分类存储
- **检索**：支持按学生 ID、课程 ID、课程名称、课程类型四种关键词检索，未命中返回明确提示
- **CSV 批量导入**：文本框批量粘贴导入，单次支持 ≥500 条，响应 ≤1 秒
- **前端展示**：单页 HTML 展示导入结果及样例初始数据

## Project Structure

```
src/main/java/com/example/enroll/
├── EnrollApplication.java          # SpringBoot 启动类
├── controller/
│   └── EnrollController.java       # 接收请求，路由分发（不含业务逻辑）
├── service/
│   ├── EnrollService.java         # 业务接口定义
│   └── impl/
│       └── EnrollServiceImpl.java # 所有业务逻辑实现（去重/排序/分类/检索）
└── entity/
    ├── EnrollRecord.java          # 选课记录实体
    └── CourseType.java            # 课程类型枚举

src/main/resources/
├── application.yml                 # SpringBoot 配置
└── templates/
    └── index.html                  # 前端单页（Thymeleaf）

src/test/java/
└── EnrollServiceTest.java         # 核心业务单元测试
pom.xml
```

## How to Run

```bash
# 构建
mvn clean package -DskipTests

# 启动
mvn spring-boot:run

# 访问页面
# http://localhost:8080

# 接口示例
# POST http://localhost:8080/api/enroll/import
# GET  http://localhost:8080/api/enroll/search?keyword=Java
```
