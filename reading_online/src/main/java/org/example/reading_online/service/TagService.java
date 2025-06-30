package org.example.reading_online.service;

import org.example.reading_online.model.pojo.Tag;
import java.util.List;

public interface TagService {
    Tag createTag(String name, String description);
    void deleteTag(Long id);
    Tag updateTag(Long id, String newName, String newDesc);
    List<Tag> getAllTags();
    List<Tag> getTagsByIds(List<Long> tagIds);

    Tag getTagById(Long id);
}