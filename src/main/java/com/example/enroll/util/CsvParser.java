package com.example.enroll.util;

import com.example.enroll.entity.CourseType;
import com.example.enroll.entity.EnrollRecord;

import java.util.ArrayList;
import java.util.List;

/**
 * CSV 解析工具类
 * 统一处理空行过滤、Trim、字段数兜底
 */
public class CsvParser {

    /**
     * 解析 CSV 文本为 EnrollRecord 列表
     *
     * @param csvText 原始 CSV 文本，每行一条，格式：studentId,courseId,courseName[,courseType]
     * @return 解析后的记录列表（已过滤空行和无效行）
     */
    public static List<EnrollRecord> parse(String csvText) {
        List<EnrollRecord> records = new ArrayList<>();
        if (csvText == null || csvText.trim().isEmpty()) {
            return records;
        }

        String[] lines = csvText.split("\n");
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue; // 过滤空行
            }
            EnrollRecord record = parseLine(trimmed);
            if (record != null) {
                records.add(record);
            }
        }
        return records;
    }

    /**
     * 解析单行 CSV
     *
     * @return 解析成功返回 EnrollRecord，失败返回 null
     */
    private static EnrollRecord parseLine(String line) {
        String[] fields = line.split(",");
        if (fields.length < 3) {
            return null; // 字段不足，跳过
        }
        String studentId = fields[0].trim();
        String courseId = fields[1].trim();
        String courseName = fields[2].trim();

        if (studentId.isEmpty() || courseId.isEmpty() || courseName.isEmpty()) {
            return null; // 必填字段为空，跳过
        }

        CourseType courseType = fields.length >= 4
                ? CourseType.fromLabel(fields[3].trim())
                : CourseType.ELECTIVE;

        return new EnrollRecord(studentId, courseId, courseName, courseType);
    }
}
