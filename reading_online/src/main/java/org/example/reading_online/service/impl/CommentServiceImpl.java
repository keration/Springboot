package org.example.reading_online.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.reading_online.enums.ErrorCode;
import org.example.reading_online.exception.BusinessException;
import org.example.reading_online.mapper.CommentMapper;
import org.example.reading_online.model.dto.comment.response.CommentDTO;
import org.example.reading_online.model.pojo.Comment;
import org.example.reading_online.model.pojo.User;
import org.example.reading_online.service.CommentService;
import org.example.reading_online.service.UserService;
import org.example.reading_online.utils.SensitiveWordFilter;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class CommentServiceImpl
        extends ServiceImpl<CommentMapper, Comment>
        implements CommentService {

    private final SensitiveWordFilter wordFilter;
    private final UserService userService;

    @Override
    @Transactional(readOnly = true)
    public IPage<CommentDTO> getComments(Long novelId, Long chapterId, Pageable pageable) {
        Page<Comment> pageParam = new Page<>(pageable.getPageNumber(), pageable.getPageSize());
        return lambdaQuery()
                .eq(Comment::getNovelId, novelId)
                .eq(Comment::getChapterId, chapterId)
                .orderByDesc(Comment::getCreateTime)
                .page(pageParam)
                .convert(c -> convertToDTO(c, userService.getById(c.getUserId())));
    }

    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
    @Override
    public CommentDTO createComment(Long novelId, Long chapterId, String content, User user) {
        if (content == null || content.trim().isEmpty()) {
            throw new BusinessException(ErrorCode.INVALID_PARAMETER);
        }

        String filtered = wordFilter.filter(content);
        if (!filtered.equals(content)) {
            throw new BusinessException(ErrorCode.CONTENT_SENSITIVE_WORD);
        }

        Comment comment = new Comment();
        comment.setNovelId(novelId);
        comment.setChapterId(chapterId);
        comment.setContent(content);
        comment.setUserId(user.getId());

        try {
            save(comment);
        } catch (DataAccessException e) {
            throw new BusinessException(ErrorCode.COMMENT_CREATE_FAILED);
        }

        return convertToDTO(comment, user);
    }

    private CommentDTO convertToDTO(Comment comment, User user) {
        return new CommentDTO(
                comment.getContent(),
                user.getNickname(),
                user.getAvatarUrl(),
                comment.getCreateTime(),
                comment.getChapterId(),
                comment.getUserId(),
                comment.getId()
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long commentId) {
        if (!removeById(commentId)) {
            throw new BusinessException(ErrorCode.COMMENT_NOT_FOUND);
        }
    }
}
