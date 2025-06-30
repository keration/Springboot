package org.example.reading_online.service.impl;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.reading_online.enums.ErrorCode;
import org.example.reading_online.exception.BusinessException;
import org.example.reading_online.mapper.CommentMapper;
import org.example.reading_online.mapper.NovelMapper;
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
    @Transactional
    public void updateNovelRating(Long novelId) {
        try {
            // 1. 校验小说存在性


            // 2. 计算平均分


            // 3. 更新评分
//            novelMapper.updateRating(novelId, averageRating);
//            log.info("评分更新成功 | novelId:{} | 新评分:{}", novelId, averageRating);

        } catch (BusinessException e) {
            log.error("业务异常 | novelId:{} | 错误码:{}", novelId, e.getErrorCode(), e);
            throw e;
        } catch (Exception e) {
            log.error("系统异常 | novelId:{}", novelId, e);
            throw new BusinessException(ErrorCode.DATABASE_OPERATION_FAILED, e);
        }
    }
}