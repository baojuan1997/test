package com.example.enroll.entity;

/**
 * 课程类型枚举
 */
public enum CourseType {
    /**
     * 公共课
     */
    PUBLIC("公共课"),
    /**
     * 专业课
     */
    PROFESSIONAL("专业课"),
    /**
     * 选修课（默认值，未识别时兜底）
     */
    ELECTIVE("选修课");

    private final String label;

    CourseType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /**
     * 根据标签文本匹配枚举值，未命中返回 ELECTIVE
     */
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
