package org.example.reading_online.model.vo;


public record ChapterListItemVO(
        Long chapterId,
        String chapterTitle,
        Integer sortOrder,
        String createTime
) {}