package com.portfolio.api.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    private Meta meta;
    private T data;

    public static <T> ApiResponse<T> success(int code, String message, T data) {
        return ApiResponse.<T>builder()
                .meta(Meta.builder()
                        .code(code)
                        .status("success")
                        .message(message)
                        .build())
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> successWithCount(int code, String message, T data, int count) {
        return ApiResponse.<T>builder()
                .meta(Meta.builder()
                        .code(code)
                        .status("success")
                        .message(message)
                        .count(count)
                        .build())
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> error(int code, String message) {
        return ApiResponse.<T>builder()
                .meta(Meta.builder()
                        .code(code)
                        .status("error")
                        .message(message)
                        .build())
                .data(null)
                .build();
    }
}
