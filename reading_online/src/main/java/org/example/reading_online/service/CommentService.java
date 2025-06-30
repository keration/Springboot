package org.example.reading_online.service;

import com.baomidou.mybatisplus.core.metadata.IPage;

import org.example.reading_online.model.dto.comment.response.CommentDTO;
import org.example.reading_online.model.pojo.User;
import org.springframework.data.domain.Pageable;

public interface CommentService {
    IPage<CommentDTO> getComments(Long novelId, Long chapterId, Pageable pageable);
    CommentDTO createComment(Long novelId, Long chapterId,String content, User user);

    void deleteComment(Long commentId);
}