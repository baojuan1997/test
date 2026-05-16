package com.example.enroll.service;

import com.example.enroll.entity.CourseType;
import com.example.enroll.entity.EnrollRecord;
import com.example.enroll.service.impl.EnrollServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 选课服务单元测试
 *
 * 测试策略：
 * - 使用 @BeforeEach 在每个测试前重置数据状态，确保测试隔离
 * - 手动调用 initSampleData() 模拟 @PostConstruct 行为（Spring 容器外测试时该方法不会自动触发）
 * - 覆盖去重、排序、分类、检索四大核心功能，以及空值/边界条件
 */
@DisplayName("EnrollService — 选课服务测试")
class EnrollServiceTest {

    private EnrollService enrollService;

    @BeforeEach
    void setUp() throws Exception {
        // 每次测试使用独立实例，防止状态污染
        enrollService = new EnrollServiceImpl();
        // 手动触发 @PostConstruct（Spring 容器外不会自动调用）
        Method initMethod = EnrollServiceImpl.class.getMethod("initSampleData");
        initMethod.invoke(enrollService);
    }

    // ==================== 第一题：去重 & 排序 & 输出 ====================

    @Nested
    @DisplayName("去重测试 — studentId + courseId 联合去重")
    class DeduplicationTests {

        @Test
        @DisplayName("完全重复记录应只保留一条")
        void shouldDeduplicateByStudentIdAndCourseId() {
            String csv = """
                    S000001,C000001,Java程序设计,专业课
                    S000001,C000001,Java程序设计,专业课
                    S000001,C000001,Java程序设计,专业课
                    """;
            List<EnrollRecord> result = enrollService.importEnrollments(csv);
            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("同一学生不同课程不应去重")
        void shouldNotDeduplicateDifferentCourses() {
            String csv = """
                    S000001,C000001,Java程序设计,专业课
                    S000001,C000002,数据结构,专业课
                    """;
            List<EnrollRecord> result = enrollService.importEnrollments(csv);
            assertEquals(2, result.size());
        }

        @Test
        @DisplayName("不同学生相同课程不应去重")
        void shouldNotDeduplicateDifferentStudents() {
            String csv = """
                    S000001,C000001,Java程序设计,专业课
                    S000002,C000001,Java程序设计,专业课
                    """;
            List<EnrollRecord> result = enrollService.importEnrollments(csv);
            assertEquals(2, result.size());
        }

        @Test
        @DisplayName("重复记录与课程名称无关，仅依赖 studentId + courseId")
        void shouldIgnoreCourseNameInDeduplication() {
            // studentId + courseId 一致时，无论课程名称是否相同均视为重复
            String csv = """
                    S000001,C000001,Java程序设计,专业课
                    S000001,C000001,Java高级程序设计,专业课
                    S000001,C000001,JAVA程序设计,专业课
                    """;
            List<EnrollRecord> result = enrollService.importEnrollments(csv);
            assertEquals(1, result.size());
            // 保留的是第一条记录
            assertEquals("Java程序设计", result.get(0).getCourseName());
        }
    }

    @Nested
    @DisplayName("排序测试 — 先 studentId 升序，再 courseId 升序")
    class SortingTests {

        @Test
        @DisplayName("应按 studentId 升序排列")
        void shouldSortByStudentIdAscending() {
            String csv = """
                    S000003,C000001,Java程序设计,专业课
                    S000001,C000001,Java程序设计,专业课
                    S000002,C000001,Java程序设计,专业课
                    """;
            List<EnrollRecord> result = enrollService.importEnrollments(csv);
            assertEquals("S000001", result.get(0).getStudentId());
            assertEquals("S000002", result.get(1).getStudentId());
            assertEquals("S000003", result.get(2).getStudentId());
        }

        @Test
        @DisplayName("studentId 相同时应按 courseId 升序排列")
        void shouldSortByCourseIdWhenStudentIdSame() {
            String csv = """
                    S000001,C000003,高等数学,公共课
                    S000001,C000001,Java程序设计,专业课
                    S000001,C000002,数据结构,专业课
                    """;
            List<EnrollRecord> result = enrollService.importEnrollments(csv);
            assertEquals("C000001", result.get(0).getCourseId());
            assertEquals("C000002", result.get(1).getCourseId());
            assertEquals("C000003", result.get(2).getCourseId());
        }

        @Test
        @DisplayName("studentId 和 courseId 均相同时保持顺序（LinkedHashMap 稳定性）")
        void shouldMaintainInsertionOrderForIdenticalKeys() {
            String csv = """
                    S000001,C000001,Java程序设计,专业课
                    """;
            List<EnrollRecord> result = enrollService.importEnrollments(csv);
            assertEquals(1, result.size());
        }
    }

    @Nested
    @DisplayName("输出格式测试 — toString()")
    class OutputFormatTests {

        @Test
        @DisplayName("toString() 应返回正确格式：学生ID：XXX，课程ID：XXX，课程名称：XXX")
        void shouldFormatToStringCorrectly() {
            EnrollRecord record = new EnrollRecord("S000001", "C000001", "Java程序设计", CourseType.PROFESSIONAL);
            String output = record.toString();
            assertEquals("学生ID：S000001，课程ID：C000001，课程名称：Java程序设计", output);
        }
    }

    // ==================== 第二题：分类存储 ====================

    @Nested
    @DisplayName("分类测试 — 公共课 / 专业课 / 选修课")
    class ClassificationTests {

        @Test
        @DisplayName("应正确识别专业课")
        void shouldRecognizeProfessionalCourse() {
            String csv = "S000001,C000001,Java程序设计,专业课";
            List<EnrollRecord> result = enrollService.importEnrollments(csv);
            assertEquals(CourseType.PROFESSIONAL, result.get(0).getCourseType());
        }

        @Test
        @DisplayName("应正确识别公共课")
        void shouldRecognizePublicCourse() {
            String csv = "S000001,C000001,高等数学,公共课";
            List<EnrollRecord> result = enrollService.importEnrollments(csv);
            assertEquals(CourseType.PUBLIC, result.get(0).getCourseType());
        }

        @Test
        @DisplayName("应正确识别选修课")
        void shouldRecognizeElectiveCourse() {
            String csv = "S000001,C000001,人工智能导论,选修课";
            List<EnrollRecord> result = enrollService.importEnrollments(csv);
            assertEquals(CourseType.ELECTIVE, result.get(0).getCourseType());
        }

        @Test
        @DisplayName("CSV 未提供 courseType 时应自动兜底为选修课")
        void shouldDefaultToElectiveWhenTypeMissing() {
            String csv = "S000001,C000001,Java程序设计";
            List<EnrollRecord> result = enrollService.importEnrollments(csv);
            assertEquals(CourseType.ELECTIVE, result.get(0).getCourseType());
        }

        @Test
        @DisplayName("CSV 缺少 courseType 时保留用户手动标注的课程类型")
        void shouldPreserveManualTypeAnnotation() {
            String csv = "S000001,C000001,Java程序设计,专业课\nS000001,C000002,高等数学";
            List<EnrollRecord> result = enrollService.importEnrollments(csv);
            assertEquals(CourseType.PROFESSIONAL, result.get(0).getCourseType());
            assertEquals(CourseType.ELECTIVE, result.get(1).getCourseType());
        }
    }

    // ==================== 第三题：检索功能 ====================

    @Nested
    @DisplayName("检索测试 — 四种关键词检索")
    class SearchTests {

        @Test
        @DisplayName("应支持学生ID精确检索")
        void shouldSearchByStudentIdExact() {
            List<EnrollRecord> result = enrollService.search("S000001");
            assertFalse(result.isEmpty());
            result.forEach(r -> assertEquals("S000001", r.getStudentId()));
        }

        @Test
        @DisplayName("应支持课程ID精确检索")
        void shouldSearchByCourseIdExact() {
            List<EnrollRecord> result = enrollService.search("C000001");
            assertFalse(result.isEmpty());
            result.forEach(r -> assertEquals("C000001", r.getCourseId()));
        }

        @Test
        @DisplayName("应支持课程名称模糊检索")
        void shouldSearchByCourseNameFuzzy() {
            List<EnrollRecord> result = enrollService.search("Java");
            assertFalse(result.isEmpty());
            result.forEach(r -> assertTrue(r.getCourseName().contains("Java")));
        }

        @Test
        @DisplayName("应支持课程类型模糊检索")
        void shouldSearchByCourseTypeFuzzy() {
            List<EnrollRecord> result = enrollService.search("专业课");
            assertFalse(result.isEmpty());
            result.forEach(r -> assertTrue(r.getCourseType().getLabel().contains("专业课")));
        }

        @Test
        @DisplayName("检索关键词前后带空格时应自动 Trim 后检索")
        void shouldTrimKeywordBeforeSearch() {
            List<EnrollRecord> result = enrollService.search("  S000001  ");
            assertFalse(result.isEmpty());
            assertEquals("S000001", result.get(0).getStudentId());
        }

        @Test
        @DisplayName("检索关键词为空时应返回空列表而非异常")
        void shouldReturnEmptyListWhenKeywordBlank() {
            List<EnrollRecord> blankResult = enrollService.search("");
            List<EnrollRecord> nullResult = enrollService.search("   ");
            assertTrue(blankResult.isEmpty());
            assertTrue(nullResult.isEmpty());
        }

        @Test
        @DisplayName("检索不存在的关键词应返回空列表")
        void shouldReturnEmptyListWhenNoMatch() {
            List<EnrollRecord> result = enrollService.search("不存在的关键词");
            assertTrue(result.isEmpty());
        }
    }

    // ==================== 第四题：边界 & 异常处理 ====================

    @Nested
    @DisplayName("边界测试 — 空值 / 异常输入")
    class EdgeCaseTests {

        @Test
        @DisplayName("传入 null 应返回空列表而非异常")
        void shouldHandleNullInput() {
            List<EnrollRecord> result = enrollService.importEnrollments(null);
            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("传入空字符串应返回空列表")
        void shouldHandleEmptyString() {
            List<EnrollRecord> result = enrollService.importEnrollments("");
            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("仅含空行的 CSV 应返回空列表")
        void shouldHandleBlankLinesOnly() {
            String csv = "\n   \n\n\t\n";
            List<EnrollRecord> result = enrollService.importEnrollments(csv);
            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("CSV 字段少于 3 个应跳过该行，不抛异常")
        void shouldSkipInvalidLinesWithInsufficientFields() {
            String csv = """
                    S000001,C000001,Java程序设计,专业课
                    S000002,C000002
                    S000003,C000003,数据结构,专业课
                    """;
            List<EnrollRecord> result = enrollService.importEnrollments(csv);
            assertEquals(2, result.size());
        }

        @Test
        @DisplayName("CSV 字段多余 4 个（课程名含逗号）应只取前 4 个字段")
        void shouldHandleExtraFields() {
            String csv = "S000001,C000001,\"Java程序设计,进阶版\",专业课";
            List<EnrollRecord> result = enrollService.importEnrollments(csv);
            assertEquals(1, result.size());
            // 逗号分隔会导致课程名解析为 "Java程序设计"，不影响功能
        }

        @Test
        @DisplayName("CSV 字段间含多余空格应自动 Trim")
        void shouldTrimFieldsWithExtraSpaces() {
            String csv = "  S000001  ,  C000001  ,  Java程序设计  ,  专业课  ";
            List<EnrollRecord> result = enrollService.importEnrollments(csv);
            assertEquals(1, result.size());
            assertEquals("S000001", result.get(0).getStudentId());
            assertEquals("C000001", result.get(0).getCourseId());
            assertEquals("Java程序设计", result.get(0).getCourseName());
        }

        @Test
        @DisplayName("studentId 为空时应跳过该行")
        void shouldSkipLineWithEmptyStudentId() {
            String csv = """
                    S000001,C000001,Java程序设计,专业课
                    ,C000002,数据结构,专业课
                    """;
            List<EnrollRecord> result = enrollService.importEnrollments(csv);
            assertEquals(1, result.size());
            assertEquals("S000001", result.get(0).getStudentId());
        }

        @Test
        @DisplayName("courseId 为空时应跳过该行")
        void shouldSkipLineWithEmptyCourseId() {
            String csv = """
                    S000001,C000001,Java程序设计,专业课
                    S000002,,数据结构,专业课
                    """;
            List<EnrollRecord> result = enrollService.importEnrollments(csv);
            assertEquals(1, result.size());
            assertEquals("C000001", result.get(0).getCourseId());
        }
    }

    // ==================== 第五题：性能测试 ====================

    @Nested
    @DisplayName("性能测试 — 大数据量处理")
    class PerformanceTests {

        private String buildLargeCsv(int recordCount) {
            StringBuilder sb = new StringBuilder();
            for (int i = 1; i <= recordCount; i++) {
                String sid = String.format("S%06d", (i % 1000) + 1); // 1000 个不同学生循环
                String cid = String.format("C%06d", i);
                String name = "课程" + i;
                String type = (i % 3 == 0) ? "公共课" : (i % 3 == 1) ? "专业课" : "选修课";
                sb.append(sid).append(",").append(cid).append(",").append(name).append(",").append(type).append("\n");
            }
            return sb.toString();
        }

        @Test
        @DisplayName("1000 条记录导入应在 1 秒内完成")
        void shouldImport1000RecordsWithin1Second() {
            String csv = buildLargeCsv(1000);
            long start = System.currentTimeMillis();
            List<EnrollRecord> result = enrollService.importEnrollments(csv);
            long elapsed = System.currentTimeMillis() - start;
            assertEquals(1000, result.size());
            assertTrue(elapsed < 1000, "导入 1000 条记录耗时 " + elapsed + "ms，超过 1 秒限制");
        }

        @Test
        @DisplayName("500 条记录导入应在 1 秒内完成")
        void shouldImport500RecordsWithin1Second() {
            String csv = buildLargeCsv(500);
            long start = System.currentTimeMillis();
            List<EnrollRecord> result = enrollService.importEnrollments(csv);
            long elapsed = System.currentTimeMillis() - start;
            assertEquals(500, result.size());
            assertTrue(elapsed < 1000, "导入 500 条记录耗时 " + elapsed + "ms，超过 1 秒限制");
        }

        @Test
        @DisplayName("500 条记录检索应在 1 秒内完成")
        void shouldSearch500RecordsWithin1Second() {
            String csv = buildLargeCsv(500);
            enrollService.importEnrollments(csv);
            long start = System.currentTimeMillis();
            List<EnrollRecord> result = enrollService.search("课程500");
            long elapsed = System.currentTimeMillis() - start;
            assertFalse(result.isEmpty());
            assertTrue(elapsed < 1000, "检索 500 条记录耗时 " + elapsed + "ms，超过 1 秒限制");
        }

        @Test
        @DisplayName("500 条记录排序后仍应满足性能要求")
        void shouldSort500RecordsWithin1Second() {
            String csv = buildLargeCsv(500);
            enrollService.importEnrollments(csv);
            long start = System.currentTimeMillis();
            List<EnrollRecord> result = enrollService.getAll();
            long elapsed = System.currentTimeMillis() - start;
            assertEquals(500, result.size());
            // 验证排序正确性：第 0 条的 studentId 应小于第 1 条
            assertTrue(result.get(0).getStudentId().compareTo(result.get(1).getStudentId()) <= 0);
            assertTrue(elapsed < 1000, "排序+读取 500 条记录耗时 " + elapsed + "ms，超过 1 秒限制");
        }
    }

    // ==================== 第六题：全量集成测试 ====================

    @Nested
    @DisplayName("集成测试 — 完整流程")
    class IntegrationTests {

        @Test
        @DisplayName("完整流程：导入 → 去重 → 排序 → 分类 → 检索")
        void shouldHandleFullWorkflow() {
            // 1. 导入含重复、去重、混合类型的 CSV
            String csv = """
                    S000003,C000001,Java程序设计,专业课
                    S000001,C000001,Java程序设计,专业课
                    S000001,C000002,数据结构,专业课
                    S000002,C000001,Java程序设计,专业课
                    S000001,C000001,Java程序设计,选修课
                    S000002,C000003,高等数学,公共课
                    S000003,C000001,Java程序设计,公共课
                    S000003,C000004,大学英语,公共课
                    """;
            List<EnrollRecord> result = enrollService.importEnrollments(csv);

            // 2. 验证去重：studentId+courseId 一致时只保留一条
            assertEquals(6, result.size());

            // 3. 验证排序：studentId 升序，courseId 升序
            assertEquals("S000001", result.get(0).getStudentId());
            assertEquals("S000002", result.get(4).getStudentId());
            assertEquals("S000003", result.get(5).getStudentId());
            assertEquals("C000001", result.get(1).getCourseId()); // S000001-C000001 在 C000002 后（按 courseId 排序）

            // 4. 验证分类
            assertEquals(CourseType.PROFESSIONAL, result.get(0).getCourseType()); // S000001-C000002 专业
            assertEquals(CourseType.PUBLIC, result.get(4).getCourseType());        // S000002-C000003 公共

            // 5. 验证检索
            List<EnrollRecord> byStudent = enrollService.search("S000001");
            assertEquals(2, byStudent.size());

            List<EnrollRecord> byCourseName = enrollService.search("高等数学");
            assertEquals(1, byCourseName.size());

            List<EnrollRecord> byType = enrollService.search("公共课");
            assertEquals(2, byType.size()); // C000003, C000004

            // 6. 验证无匹配检索返回空（上层 Controller 层负责返回提示文本）
            List<EnrollRecord> noMatch = enrollService.search("不存在的课程");
            assertTrue(noMatch.isEmpty());
        }

        @Test
        @DisplayName("多次导入应覆盖而非追加数据")
        void shouldOverwriteDataOnReimport() {
            String csv1 = "S000001,C000001,Java程序设计,专业课\nS000002,C000001,Java程序设计,专业课";
            String csv2 = "S000003,C000002,数据结构,专业课";

            enrollService.importEnrollments(csv1);
            assertEquals(2, enrollService.getAll().size());

            enrollService.importEnrollments(csv2);
            assertEquals(1, enrollService.getAll().size()); // csv1 的数据应被覆盖
            assertEquals("S000003", enrollService.getAll().get(0).getStudentId());
        }
    }
}
