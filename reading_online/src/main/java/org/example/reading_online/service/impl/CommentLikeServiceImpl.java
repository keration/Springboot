package org.example.reading_online.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.example.reading_online.enums.ErrorCode;
import org.example.reading_online.exception.BusinessException;
import org.example.reading_online.mapper.CommentLikeMapper;
import org.example.reading_online.mapper.CommentMapper;
import org.example.reading_online.model.pojo.CommentLike;
import org.example.reading_online.service.CommentLikeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
public class CommentLikeServiceImpl implements CommentLikeService {
    private final CommentLikeMapper likeMapper;
    private final CommentMapper commentMapper;

    @Transactional
    @Override
    public void likeComment(Long userId, Long commentId) {


        // 防止重复点赞
        if (likeMapper.exists(new LambdaQueryWrapper<CommentLike>()
                .eq(CommentLike::getUserId, userId)
                .eq(CommentLike::getCommentId, commentId))) {
            throw new BusinessException(ErrorCode.LIKE_DUPLICATE);
        }

        CommentLike like = CommentLike.builder()
                .userId(userId)
                .commentId(commentId)
                .build();

        likeMapper.insert(like);


    }

    @Transactional
    @Override
    public void cancelLike(Long userId, Long commentId) {
        int deleted = likeMapper.delete(new LambdaQueryWrapper<CommentLike>()
                .eq(CommentLike::getUserId, userId)
                .eq(CommentLike::getCommentId, commentId));

        if (deleted > 0) {

        }
    }
}