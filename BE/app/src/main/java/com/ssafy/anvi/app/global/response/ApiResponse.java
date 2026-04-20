package com.ssafy.anvi.app.global.response;

import java.util.List;

public record ApiResponse<T> (boolean success,
                              String code,
                              String message,
                              T data,
                              List<FieldErrorDetail> errors) {

    public static <T> ApiResponse<T> success(T data) {
        return success("요청이 성공적으로 처리되었습니다.", data);
    }
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, "SUCCESS", message, data, null);
    }

    public static ApiResponse<Void> fail(String code, String message) {
        return fail(code, message, null);
    }
    public static ApiResponse<Void> fail(String code, String message, List<FieldErrorDetail> errors) {
        return new ApiResponse<>(false, code, message, null, errors);
    }


    public record FieldErrorDetail(String field, Object rejectedValue, String reason) {}
}
