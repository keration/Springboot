package org.example.reading_online.model.dto.novel.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.example.reading_online.model.pojo.Author;
import org.example.reading_online.model.pojo.Novel;

import java.time.LocalDateTime;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class NovelDetailDTO {
    private String title;
    private Author author;
    private String categoryId;
    private String coverImage;
    private String description;
    private Novel.Status status;
    private Integer wordCount;
    private LocalDateTime startTime;
    private Boolean isNew;
    private Boolean recommend;
}
