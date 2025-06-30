package org.example.reading_online.model.dto.login.response;

import java.time.LocalDateTime;
import java.util.List;

public record LoginResponse(
        LoginData data,
        LocalDateTime timestamp
) {
    public LoginResponse {
        if (data.expiresInSeconds() <= 0) {  // 验证逻辑保留
            throw new IllegalArgumentException("过期时间必须大于0");
        }
    }

    public record LoginData(
            String token,
            String username,
            String avatarUrl,
            Long id,
            List<String> roles,  // 保持为 List<String>
            long expiresInSeconds  // 明确时间单位
    ) {}
}