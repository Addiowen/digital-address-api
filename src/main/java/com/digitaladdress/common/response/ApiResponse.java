package com.digitaladdress.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private boolean success;
    private T       data;
    private ErrorInfo error;
    private Meta    meta;

    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
            .success(true)
            .data(data)
            .meta(Meta.now())
            .build();
    }

    public static <T> ApiResponse<T> error(String code, String message) {
        return ApiResponse.<T>builder()
            .success(false)
            .error(ErrorInfo.of(code, message))
            .meta(Meta.now())
            .build();
    }

    public static <T> ApiResponse<T> validationError(String code, String message,
                                                       List<Map<String, String>> details) {
        return ApiResponse.<T>builder()
            .success(false)
            .error(ErrorInfo.withDetails(code, message, details))
            .meta(Meta.now())
            .build();
    }

    @Data
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ErrorInfo {
        private String code;
        private String message;
        private List<Map<String, String>> details;
        private Integer retryAfterSeconds;

        public static ErrorInfo of(String code, String message) {
            return ErrorInfo.builder().code(code).message(message).build();
        }

        public static ErrorInfo withDetails(String code, String message,
                                             List<Map<String, String>> details) {
            return ErrorInfo.builder().code(code).message(message).details(details).build();
        }
    }

    @Data
    @Builder
    public static class Meta {
        private String requestId;
        private OffsetDateTime timestamp;

        public static Meta now() {
            return Meta.builder()
                .requestId("req_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16))
                .timestamp(OffsetDateTime.now())
                .build();
        }
    }
}
