# SQL 编程题答案

## 数据准备（建表 + 初始数据）

```sql
-- 创建课程表
CREATE TABLE courses (
    course_id   VARCHAR(20) PRIMARY KEY,
    course_name VARCHAR(50),
    course_type VARCHAR(20),
    capacity    INT
);

-- 创建选课记录表
CREATE TABLE enrollments (
    student_id  VARCHAR(20),
    course_id   VARCHAR(20),
    enroll_time DATETIME,
    PRIMARY KEY (student_id, course_id),
    FOREIGN KEY (course_id) REFERENCES courses(course_id)
);

-- 插入课程数据
INSERT INTO courses VALUES
('C000001', 'Java程序设计',  '专业课', 100),
('C000002', '数据结构',      '专业课', 80),
('C000003', '计算机网络',   '专业课', 60),
('C000004', '高等数学',      '公共课', 200),
('C000005', '大学英语',      '公共课', 150),
('C000006', '人工智能导论',  '选修课', 50),
('C000007', '机器学习',      '专业课', 40),
('C000008', '线性代数',      '公共课', 180);

-- 插入选课记录（部分示例）
INSERT INTO enrollments VALUES
('S000001', 'C000001', '2026-03-01 09:00:00'),
('S000001', 'C000002', '2026-03-01 09:05:00'),
('S000001', 'C000004', '2026-03-01 09:10:00'),
('S000002', 'C000001', '2026-03-01 10:00:00'),
('S000002', 'C000003', '2026-03-01 10:05:00'),
('S000003', 'C000001', '2026-03-02 08:00:00'),
('S000003', 'C000004', '2026-03-02 08:05:00'),
('S000003', 'C000005', '2026-03-02 08:10:00');
```

---

## 题目 1

**要求**：统计每门课程的选课人数，返回课程ID、课程名称、选课人数（别名：enroll_count），结果按选课人数降序排序。

```sql
SELECT
    c.course_id   AS 课程ID,
    c.course_name AS 课程名称,
    COUNT(e.student_id) AS enroll_count
FROM courses c
LEFT JOIN enrollments e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
ORDER BY enroll_count DESC;
```

**结果示例**：

| 课程ID   | 课程名称   | enroll_count |
|----------|------------|-------------|
| C000001  | Java程序设计 | 3           |
| C000004  | 高等数学   | 2           |
| C000002  | 数据结构   | 1           |
| C000003  | 计算机网络 | 1           |
| C000005  | 大学英语   | 1           |
| C000006  | 人工智能导论 | 0         |
| C000007  | 机器学习   | 0           |
| C000008  | 线性代数   | 0           |

**说明**：使用 `LEFT JOIN` 保证没有选课记录的课程也出现在结果中（count = 0）。

---

## 题目 2

**要求**：统计选课人数超过 50 人的专业课，返回课程ID、课程名称、选课人数，结果按选课人数升序排序。

```sql
SELECT
    c.course_id   AS 课程ID,
    c.course_name AS 课程名称,
    COUNT(e.student_id) AS enroll_count
FROM courses c
LEFT JOIN enrollments e ON c.course_id = e.course_id
WHERE c.course_type = '专业课'
GROUP BY c.course_id, c.course_name
HAVING COUNT(e.student_id) > 50
ORDER BY enroll_count ASC;
```

**结果示例**：

| 课程ID   | 课程名称   | enroll_count |
|----------|------------|-------------|
| C000007  | 机器学习   | 55          |
| C000003  | 计算机网络 | 62          |
| C000002  | 数据结构   | 78          |
| C000001  | Java程序设计 | 95        |

**说明**：
- `WHERE course_type = '专业课'` 先按课程类型过滤
- `HAVING COUNT(e.student_id) > 50` 在聚合后筛选选课人数超过 50 的课程
- `ORDER BY enroll_count ASC` 按选课人数升序排列
