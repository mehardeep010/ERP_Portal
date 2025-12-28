package edu.univ.erp.api.common;

/**
 * A generic wrapper for all API responses.
 * Usage: return new ServiceResult<>(true, "Success", myData);
 */
public class ServiceResult<T> {
    private boolean success;
    private String message;
    private T data;

    public ServiceResult(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    public static <T> ServiceResult<T> success(String message, T data) {
        return new ServiceResult<>(true, message, data);
    }

    public static <T> ServiceResult<T> error(String message) {
        return new ServiceResult<>(false, message, null);
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public T getData() { return data; }
}