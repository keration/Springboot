package org.example.reading_online.service;

public interface CommentLikeService {
    void likeComment(Long userId, Long commentId);
    void cancelLike(Long userId, Long commentId);
}