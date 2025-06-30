package org.example.reading_online.model.dto.tag;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TagDTO {
    private Long id;
    private String name;
    private String colorCode; // 标签展示色值
}