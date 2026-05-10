package de.jotibi.politicssim.web;

public record ApiResponse<T>(boolean success, boolean initialized, T data, String message) {
    public static <T> ApiResponse<T> ok(boolean initialized, T data) {
        return new ApiResponse<>(true, initialized, data, null);
    }

    public static <T> ApiResponse<T> empty(String message) {
        return new ApiResponse<>(true, false, null, message);
    }

    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, false, null, message);
    }
}
