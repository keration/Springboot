package org.example.reading_online.converter;

import org.example.reading_online.model.dto.tag.response.TagResponse;
import org.example.reading_online.model.pojo.Tag;

public class TagConverter {
    public static TagResponse toResponse(Tag tag) {
        return new TagResponse(
                tag.getId(),
                tag.getName(),
                tag.getDescription(),
                tag.getCreateTime(),
                tag.getUpdateTime()
        );
    }
}