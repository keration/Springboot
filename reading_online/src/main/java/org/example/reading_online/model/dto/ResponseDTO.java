package org.example.reading_online.model.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class ResponseDTO<T> {
    private int code;
    private String message;
    private T data;
    private LocalDateTime timestamp; // 新增时间戳字段

    // 全参构造函数（需与字段匹配）
    public ResponseDTO(int code, String message, T data, LocalDateTime timestamp) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = timestamp; // 初始化时间戳
    }

    // ==== 成功响应 ====
    public static <T> ResponseDTO<T> success(T data) {
        return new ResponseDTO<>(200, "成功", data, LocalDateTime.now());
    }

    public static <T> ResponseDTO<T> success(String message, T data) {
        return new ResponseDTO<>(200, message, data, LocalDateTime.now());
    }

    // ==== 错误响应 ====
    public static<T> ResponseDTO<T> error(int code, String message) {
        return new ResponseDTO<>(code, message, null, LocalDateTime.now());
    }

    public static <T> ResponseDTO<T> error(int code, String message, T errorData) {
        return new ResponseDTO<>(code, message, errorData, LocalDateTime.now());
    }
}