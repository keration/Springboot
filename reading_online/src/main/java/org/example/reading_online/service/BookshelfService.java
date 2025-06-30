package org.example.reading_online.service;

import org.example.reading_online.model.pojo.Novel;


import java.util.List;
import java.util.Map;

public interface BookshelfService {
    void addToBookshelf(Long userId, Long novelId);
    void removeFromBookshelf(Long userId, Long novelId);
    List<Novel> getAllBooksInBookshelf(Long userId);
    Map<String, Long> getCategoryStats(Long userId);
}
