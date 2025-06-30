package org.example.reading_online.model.vo;


import java.time.LocalDateTime;

public record ReadingHistoryVO(
        Long novelId,
        String novelTitle,
        Long chapterId,
        String chapterTitle,
        Integer progress,
        LocalDateTime updateTime
) {}