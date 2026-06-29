package io.hd_backend.blogtest.common.dto;

public record ApiResponse<T>(
        boolean success,
        String message,
        T data,
        ErrorBody error
) {

    public static <T> ApiResponse<T> ok(T data, String successMessage) {
        return new ApiResponse<>(
                true,
                successMessage,
                data,
                null
        );
    }

    public static <T> ApiResponse<T> created(T data, String successMessage) {
        return ok(
                data,
                successMessage
        );
    }

    public static ApiResponse<Void> ok(String successMessage)
    {
        return ok(null, successMessage);
    }

    public static <T> ApiResponse<T> fail(String code, String errorMessage) {
        return new ApiResponse<>(
                false,
                errorMessage,
                null,
                new ErrorBody(code, errorMessage)
        );
    }
    public record ErrorBody(String code, String message) {
    }
}
