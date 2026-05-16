package com.example.enroll.service;

import com.example.enroll.entity.EnrollRecord;

import java.util.List;

/**
 * 选课服务接口
 */
public interface EnrollService {

    /**
     * 导入选课记录（解析、去重、排序、分类）
     *
     * @param csvText CSV文本，每行一条，格式：studentId,courseId,courseName[,courseType]
     * @return 处理后的选课记录列表
     */
    List<EnrollRecord> importEnrollments(String csvText);

    /**
     * 关键词检索
     *
     * @param keyword 检索关键词（学生ID / 课程ID / 课程名称 / 课程类型）
     * @return 匹配记录列表
     */
    List<EnrollRecord> search(String keyword);

    /**
     * 获取全量选课记录
     */
    List<EnrollRecord> getAll();

    /**
     * 清除所有记录
     */
    void clear();
}
