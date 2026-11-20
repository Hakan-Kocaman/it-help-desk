package com.hakan.webproject.tool;

import org.springframework.http.ResponseEntity;

public class ServiceResult<T> {

    private boolean success;
    private String message;
    private T data;
    private int statusCode;

    public ServiceResult() {
    }

    public ServiceResult(boolean success, String message, T data, int statusCode) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.statusCode = statusCode;
    }

    public static <T> ServiceResult<T> ok() {
        return ok(null, null, 200);
    }

    public static <T> ServiceResult<T> ok(T data) {
        return ok(data, null, 200);
    }

    public static <T> ServiceResult<T> ok(T data, String message) {
        return ok(data, message, 200);
    }

    public static <T> ServiceResult<T> ok(T data, String message, int statusCode) {
        return new ServiceResult<>(true, message, data, statusCode);
    }

    public static <T> ServiceResult<T> fail(String message) {
        return fail(message, 400);
    }

    public static <T> ServiceResult<T> fail(String message, int statusCode) {
        return new ServiceResult<>(false, message, null, statusCode);
    }

    public static ResponseEntity<Object> toResponseEntity(ServiceResult<?> result) {
        Object body = result.isSuccess() && result.getData() != null
                ? result.getData()
                : result.getMessage();
        return ResponseEntity.status(result.getStatusCode()).body(body);
    }

    public ResponseEntity<Object> toResponseEntity() {
        return toResponseEntity(this);
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }
}
