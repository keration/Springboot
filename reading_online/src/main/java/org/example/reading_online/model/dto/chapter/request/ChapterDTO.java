package org.example.reading_online.model.dto.chapter.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ChapterDTO {
    private Long id;
    private String content;
    private String chapterTitle;
    private Integer chapterOrder;
}
