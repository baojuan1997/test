package com.example.enroll.dto;

import com.example.enroll.entity.EnrollRecord;

import java.util.List;

/**
 * 统一响应体
 */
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

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public List<EnrollRecord> getData() {
        return data;
    }

    public void setData(List<EnrollRecord> data) {
        this.data = data;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
