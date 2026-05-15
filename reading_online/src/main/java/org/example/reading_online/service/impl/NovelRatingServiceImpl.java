package org.example.reading_online.service.impl;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.reading_online.enums.ErrorCode;
import org.example.reading_online.exception.BusinessException;
import org.example.reading_online.mapper.CommentMapper;
import org.example.reading_online.mapper.NovelMapper;
import org.example.reading_online.model.pojo.Novel;
import org.example.reading_online.service.NovelRatingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class NovelRatingServiceImpl implements NovelRatingService {
    private final NovelMapper novelMapper;
    private final CommentMapper commentMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateNovelRating(Long novelId) {
        Novel novel = novelMapper.selectById(novelId);
        if (novel == null) {
            throw new BusinessException(ErrorCode.NOVEL_NOT_FOUND);
        }

        Double averageRating = commentMapper.selectAverageRatingByNovelId(novelId);
        if (averageRating == null) {
            averageRating = 0.0;
        }

        novel.setRating(averageRating);
        novelMapper.updateById(novel);
        log.info("评分更新成功 | novelId:{} | 新评分:{}", novelId, averageRating);
    }
}
