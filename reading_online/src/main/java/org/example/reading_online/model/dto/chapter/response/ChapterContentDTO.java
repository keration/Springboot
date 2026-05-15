package org.example.reading_online.model.dto.chapter.response;

import lombok.Data;
import lombok.Getter;

@Getter
@Data
public class ChapterContentDTO {
    // Getter方法（必须包含）
    private Long id;          // 章节ID
    private String content;    // 正文内容
    private String chapterTitle; // 章节标题

    // 构造函数（需与数据库实体转换逻辑配合）
    public ChapterContentDTO(Long id, String content, String chapterTitle) {
        this.id = id;
        this.content = content;
        this.chapterTitle = chapterTitle;
    }

}