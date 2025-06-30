package org.example.reading_online.model.dto.Chapter.request;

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
