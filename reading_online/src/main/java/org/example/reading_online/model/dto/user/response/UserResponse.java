package org.example.reading_online.model.dto.user.response;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String username,
        String email,
        LocalDateTime createTime
) {}