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

    /**
     * 全量选课记录，线程安全
     * MVP 阶段用内存存储，生产环境迁移至数据库
     */
    private final List<EnrollRecord> store = new CopyOnWriteArrayList<>();

    /**
     * 首次加载时预置样例数据
     * 页面首次访问时展示，无需用户手动导入
     */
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

        // 1. 解析 CSV 行
        List<EnrollRecord> parsed = parseLines(csvText);

        // 2. 去重（studentId + courseId 联合去重）
        Map<String, EnrollRecord> deduped = new LinkedHashMap<>();
        for (EnrollRecord r : parsed) {
            String key = buildKey(r);
            deduped.putIfAbsent(key, r);
        }

        // 3. 排序（studentId 升序，相同时按 courseId 升序）
        List<EnrollRecord> sorted = deduped.values().stream()
                .sorted(Comparator
                        .comparing(EnrollRecord::getStudentId)
                        .thenComparing(EnrollRecord::getCourseId))
                .collect(Collectors.toList());

        // 4. 分类（自动识别 courseType，兜底为 ELECTIVE）
        for (EnrollRecord r : sorted) {
            if (r.getCourseType() == null) {
                r.setCourseType(CourseType.ELECTIVE);
            }
        }

        // 5. 写入内存存储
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

    // ========== 私有辅助方法 ==========

    /**
     * 解析 CSV 文本为 EnrollRecord 列表
     */
    private List<EnrollRecord> parseLines(String csvText) {
        List<EnrollRecord> records = new ArrayList<>();
        String[] lines = csvText.split("\n");
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue; // 过滤空行
            }
            String[] fields = trimmed.split(",");
            if (fields.length < 3) {
                continue; // 容忍字段不足，跳过该行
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

    /**
     * 构建去重键
     */
    private String buildKey(EnrollRecord r) {
        return r.getStudentId() + "#" + r.getCourseId();
    }

    /**
     * 判断记录是否匹配关键词
     * 精确匹配：studentId / courseId
     * 模糊匹配：courseName / courseType
     */
    private boolean matchesKeyword(EnrollRecord r, String keyword) {
        if (r.getStudentId().equals(keyword)) return true;
        if (r.getCourseId().equals(keyword)) return true;
        if (r.getCourseName().contains(keyword)) return true;
        if (r.getCourseType().getLabel().contains(keyword)) return true;
        return false;
    }
}
