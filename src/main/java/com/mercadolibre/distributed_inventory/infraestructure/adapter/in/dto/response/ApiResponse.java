package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record ApiResponse<T>(

        String status,

        String message,

        T data,

        LocalDateTime timestamp,

        Integer count
) {

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>("SUCCESS", "Operation completed successfully", data, LocalDateTime.now(),null);
    }

    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>("SUCCESS", message, data, LocalDateTime.now(),null);
    }


    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>("ERROR", message, null, LocalDateTime.now(),null);
    }

    public static <T> ApiResponse<List<T>> successList(List<T> data) {
        return new ApiResponse<>("SUCCESS",
                String.format("Retrieved %d items successfully", data.size()),
                data,
                LocalDateTime.now(),
                data.size());
    }

    public static <T> ApiResponse<List<T>> successList(String message, List<T> data) {
        return new ApiResponse<>("SUCCESS",
                message,
                data,
                LocalDateTime.now(),
                data.size());
    }

    public static <T> ApiResponse<List<T>> emptyList(String message) {
        return new ApiResponse<>("SUCCESS",
                message,
                List.of(),
                LocalDateTime.now(),
                0);
    }

    public boolean isEmpty() {
        if (data instanceof List<?> list) {
            return list.isEmpty();
        }
        return data == null;
    }

    public boolean isSuccess() {
        return "SUCCESS".equals(status);
    }
}

