package org.example.reading_online.service;

import org.springframework.scheduling.annotation.Async;

public interface NovelRatingService {

    /**
     * 异步更新小说评分
     * @param novelId 小说ID
     */
    @Async
    void updateNovelRating(Long novelId);
}