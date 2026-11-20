package com.hakan.webproject.tool;

import lombok.Getter;
import lombok.Setter;
import org.springframework.http.ResponseEntity;


@Getter
@Setter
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

    public static <T> ServiceResult<T> ok(T data, int statusCode) {
        return new ServiceResult<>(true, null, data, statusCode);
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

}
