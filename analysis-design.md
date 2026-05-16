# 分析及设计

---

## 1. 核心数据模型

### 1.1 实体表设计

#### students（学生表）

| 字段名 | 数据类型 | 说明 | 约束 |
|--------|----------|------|------|
| student_id | VARCHAR(20) | 学生ID | **PK**，格式：S+6位数字 |
| student_name | VARCHAR(50) | 学生姓名 | NOT NULL |
| student_gender | VARCHAR(2) | 性别 | 男/女 |
| student_major | VARCHAR(50) | 所属院系/专业 | NOT NULL |
| student_grade | INT | 年级 | 2020-2026 |
| create_time | DATETIME | 建档时间 | DEFAULT CURRENT_TIMESTAMP |

#### teachers（教师表）

| 字段名 | 数据类型 | 说明 | 约束 |
|--------|----------|------|------|
| teacher_id | VARCHAR(20) | 教师ID | **PK**，格式：T+6位数字 |
| teacher_name | VARCHAR(50) | 教师姓名 | NOT NULL |
| teacher_gender | VARCHAR(2) | 性别 | 男/女 |
| teacher_title | VARCHAR(20) | 职称 | 助教/讲师/副教授/教授 |
| teacher_dept | VARCHAR(50) | 所属院系 | NOT NULL |
| create_time | DATETIME | 建档时间 | DEFAULT CURRENT_TIMESTAMP |

#### courses（课程表）

| 字段名 | 数据类型 | 说明 | 约束 |
|--------|----------|------|------|
| course_id | VARCHAR(20) | 课程ID | **PK**，格式：C+6位数字 |
| course_name | VARCHAR(50) | 课程名称 | NOT NULL |
| course_type | VARCHAR(20) | 课程类型 | 公共课/专业课/选修课 |
| capacity | INT | 课程容量 | > 0 |
| teacher_id | VARCHAR(20) | 任课教师ID | **FK** → teachers.teacher_id |
| create_time | DATETIME | 创建时间 | DEFAULT CURRENT_TIMESTAMP |

#### enrollments（选课记录表）

| 字段名 | 数据类型 | 说明 | 约束 |
|--------|----------|------|------|
| student_id | VARCHAR(20) | 学生ID | **PK**（部分），**FK** → students.student_id |
| course_id | VARCHAR(20) | 课程ID | **PK**（部分），**FK** → courses.course_id |
| enroll_time | DATETIME | 选课时间 | DEFAULT CURRENT_TIMESTAMP |
| status | VARCHAR(10) | 选课状态 | 选中/退选 |

### 1.2 ER 图

```
┌─────────────────┐       ┌─────────────────┐
│    students     │       │    teachers     │
├─────────────────┤       ├─────────────────┤
│ PK student_id   │       │ PK teacher_id   │
│   student_name  │       │   teacher_name │
│   student_gender│       │   teacher_gender│
│   student_major │       │   teacher_title │
│   student_grade │       │   teacher_dept  │
└────────┬────────┘       └────────┬────────┘
         │                          │
         │ 1:N                     │ 1:N
         ▼                          ▼
┌─────────────────┐       ┌─────────────────┐
│   enrollments   │       │    courses      │
├─────────────────┤       ├─────────────────┤
│ PK FK student_id│◄──────│ PK course_id   │
│ PK FK course_id │       │   course_name  │
│   enroll_time   │       │   course_type  │
│   status        │──────►│ FK teacher_id  │
└─────────────────┘       │   capacity     │
                           └─────────────────┘
```

### 1.3 表间关联关系

- `students` ↔ `enrollments`：一对多（一个学生可以选多门课）
- `courses` ↔ `enrollments`：一对多（一门课可以被多名学生选择）
- `teachers` ↔ `courses`：一对多（一位教师可以任教多门课程）
- `enrollments` 是关联表，联合 `student_id` + `course_id` 作为主键

---

## 2. 并发风险分析

### 2.1 核心并发问题

**选课高峰期（开学前 1-2 周）**，高并发场景下的典型风险：

#### 风险 1：超容量选课（Race Condition）

```
时间线：
T1 时刻：课程A容量=100，当前已选99人
T2 时刻：学生甲查询剩余容量 → 99人，可选
T3 时刻：学生乙查询剩余容量 → 99人，可选
T4 时刻：学生甲提交选课 → 写入成功，100人
T5 时刻：学生乙提交选课 → 写入成功，101人 ← 超容量！
```

**根本原因**：查询和写入之间存在时间窗口，多个线程并发读到相同状态后均认为自己可以写入。

#### 风险 2：重复选课（Duplicate Enrollment）

```
时间线：
T1 时刻：学生甲点击「提交选课」按钮（网络卡顿）
T2 时刻：前端未收到响应，学生甲再次点击
T3 时刻：后端收到两次相同的选课请求
T4 时刻：两条记录均写入数据库 ← 重复选课！
```

### 2.2 解决方案

**方案：数据库乐观锁 + 唯一约束 + 幂等性校验**

```sql
-- 1. enrollments 表设置联合唯一约束（防止重复选课）
ALTER TABLE enrollments
ADD CONSTRAINT uk_student_course UNIQUE (student_id, course_id);

-- 2. courses 表设置容量字段（选课前校验）
-- 3. 在 Service 层事务中，先原子计数再插入
```

```java
// Service 层伪代码
@Transactional
public void enroll(String studentId, String courseId) {
    // 原子操作：占用一个名额（行锁）
    int affected = courseMapper.decrementCapacity(courseId);
    if (affected == 0) {
        throw new RuntimeException("容量已满，选课失败");
    }
    // 插入选课记录（唯一约束兜底）
    enrollmentsMapper.insert(studentId, courseId);
}
```

**效果**：
- 唯一约束兜底 → 避免重复选课写入
- 原子扣减容量（乐观锁） → 避免超卖
- 事务保证一致性 → 查询+写入原子化

---

## 3. 数据库索引设计

### 3.1 courses 表（课程表）

| 索引名 | 字段 | 索引类型 | 设计理由 |
|--------|------|----------|---------|
| `idx_course_type` | `course_type` | **普通索引** | 题目2中按课程类型过滤专业课，需索引加速 WHERE 筛选 |
| `idx_teacher_id` | `teacher_id` | **普通索引** | 关联教师表，按教师查询其任教课程时使用 |
| `idx_course_name` | `course_name` | **普通索引** | 支持课程名称模糊检索（生产环境建议改为全文索引） |

```sql
-- 建表时创建
CREATE TABLE courses (
    course_id   VARCHAR(20) PRIMARY KEY,
    course_name VARCHAR(50) NOT NULL,
    course_type VARCHAR(20),
    capacity    INT,
    teacher_id  VARCHAR(20),
    create_time DATETIME,
    INDEX idx_course_type (course_type),
    INDEX idx_teacher_id (teacher_id),
    INDEX idx_course_name (course_name)
);
```

### 3.2 enrollments 表（选课记录表）

| 索引名 | 字段 | 索引类型 | 设计理由 |
|--------|------|----------|---------|
| `PRIMARY KEY` | `(student_id, course_id)` | **聚簇索引（复合主键）** | 题目1统计选课人数，GROUP BY course_id 利用主键索引；学生查询自己选课记录也使用 student_id 前缀 |
| `idx_course_enroll_count` | `course_id` | **普通索引（冗余）** | 题目1统计每门课选课人数，COUNT 聚合频繁，加索引避免全表扫描 |
| `idx_student_id` | `student_id` | **普通索引** | 查询某学生的全部选课记录，1:N 查询中 N 侧字段 |
| `idx_enroll_time` | `enroll_time` | **普通索引** | 按时间范围查询选课记录（如统计某时间段选课高峰） |

```sql
-- 建表时创建
CREATE TABLE enrollments (
    student_id  VARCHAR(20) NOT NULL,
    course_id   VARCHAR(20) NOT NULL,
    enroll_time DATETIME,
    status      VARCHAR(10),
    PRIMARY KEY (student_id, course_id),
    INDEX idx_course_enroll_count (course_id),
    INDEX idx_student_id (student_id),
    INDEX idx_enroll_time (enroll_time)
);
```

### 3.3 索引设计原则

1. **复合主键覆盖题目需求**：`enrollments(student_id, course_id)` 作为主键，天然支持按 student_id 查询（等值查找）和按 course_id 聚合统计，两道 SQL 均可利用主键索引
2. **字段区分度决定索引选择**：course_type 区分度低（仅3种值），但题目2的 WHERE 条件依赖它，仍需建索引
3. **避免过多索引**：每新增一条记录需同步更新所有索引，增加写入开销，控制在 3-4 个以内
4. **遵循最左前缀原则**：查询条件顺序应与复合索引字段顺序一致
