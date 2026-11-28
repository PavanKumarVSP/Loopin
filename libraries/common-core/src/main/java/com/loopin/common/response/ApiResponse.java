
package com.loopin.common.response;

import java.time.Instant;

public record ApiResponse<T>(
        String status,
        String message,
        T data,
        Instant timestamp
) {

    // Successful API response
    public static <T> ApiResponse<T> success(
            String message, T data) {

        return new ApiResponse<>(
                "SUCCESS",
                message,
                data,
                Instant.now()
        );
    }

    // Failed API response
    public static <T> ApiResponse<T> failure(
            String message) {

        return new ApiResponse<>(
                "FAILURE",
                message,
                null,
                Instant.now()
        );
    }
}
