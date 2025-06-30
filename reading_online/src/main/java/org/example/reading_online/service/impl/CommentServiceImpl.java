package org.example.reading_online.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.reading_online.mapper.CommentMapper;
import org.example.reading_online.model.dto.comment.response.CommentDTO;
import org.example.reading_online.model.pojo.Comment;
import org.example.reading_online.model.pojo.User;
import org.example.reading_online.service.ChapterService;
import org.example.reading_online.service.CommentService;
import org.example.reading_online.service.NovelRatingService;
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
        extends ServiceImpl<CommentMapper, Comment>  // 继承MyBatis-Plus基类（网页3、5）
        implements CommentService {

    private final SensitiveWordFilter wordFilter;
    private final NovelRatingService ratingService;
    private final UserService userService;
    private final ChapterService chapterService;

    @Override
    public IPage<CommentDTO> getComments(Long novelId, Long chapterId, Pageable pageable) {
        Page<Comment> pageParam = new Page<>(pageable.getPageNumber(), pageable.getPageSize());
        return lambdaQuery()
                .eq(Comment::getNovelId, novelId)
                .eq(Comment::getChapterId, chapterId)
                .orderByDesc(Comment::getCreateTime)
                .page(pageParam)  // 直接调用 ServiceImpl 的 page 方法
                .convert(c -> convertToDTO(c, userService.getById(c.getUserId()))); // 延迟加载用户信息
    }


    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
    @Override
    public CommentDTO createComment(Long novelId, Long chapterId, String content, User user) {
        Comment comment = new Comment();
        comment.setNovelId(novelId);
        comment.setChapterId(chapterId);
        comment.setContent(content);
        comment.setUserId(user.getId());

        try {
            save(comment);
        } catch (DataAccessException e) {
            throw new ServiceException("评论保存失败", e);
        }

        // 方案1：直接判断 boolean 结果
//        boolean success = chapterService.lambdaUpdate()
//                .setSql("comment_count = comment_count + 1")
//                .eq(Chapter::getId, chapterId)
//                .update();
//
//        if (!success) {
//            throw new ServiceException("章节评论数更新失败");
//        }

        return convertToDTO(comment, user);
    }

    private CommentDTO convertToDTO(Comment comment, User user) {
        return new CommentDTO(
                comment.getContent(),
                user.getNickname(),
                user.getAvatarUrl(),
                comment.getCreateTime(),
                comment.getChapterId(),  // 新增参数（需确保Comment类有getChapterId方法）
                comment.getUserId(),
                comment.getId()
        );
    }

    public class ServiceException extends RuntimeException {
        public ServiceException(String message) {
            super(message);
        }
        public ServiceException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    @Override
    public void deleteComment(Long commentId) {
        // 可根据需要添加权限校验或业务逻辑
        baseMapper.deleteById(commentId);
    }
}