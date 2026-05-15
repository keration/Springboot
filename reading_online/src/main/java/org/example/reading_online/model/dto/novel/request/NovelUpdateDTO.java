package org.example.reading_online.model.dto.novel.request;

import lombok.Data;

@Data
public class NovelUpdateDTO {
    private String title;
    private String authorName;
    private String coverImage;
    private String description;
    private Boolean recommend;
    private Boolean isNew;
}
