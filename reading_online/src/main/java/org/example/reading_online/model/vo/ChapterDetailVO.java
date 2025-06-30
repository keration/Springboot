package org.example.reading_online.model.vo;

public record ChapterDetailVO(
        Long chapterId,
        String chapterTitle,
        String content,
        Integer sortOrder,
        String prevChapterId,
        String nextChapterId,
        String novelTitle
) {}