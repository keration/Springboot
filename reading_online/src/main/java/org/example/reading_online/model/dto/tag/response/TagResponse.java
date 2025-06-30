package org.example.reading_online.model.dto.tag.response;


import java.time.LocalDateTime;

public record TagResponse(
        Long id,
        String name,
        String description,
        LocalDateTime createTime,
        LocalDateTime updateTime
) {}