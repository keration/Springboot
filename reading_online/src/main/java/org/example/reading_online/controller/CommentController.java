package org.example.reading_online.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.example.reading_online.model.dto.comment.response.CommentDTO;
import org.example.reading_online.model.pojo.User;
import org.example.reading_online.security.config.CustomUserDetails;
import org.example.reading_online.service.CommentService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {
    private final CommentService commentService;

    @GetMapping("/get/comment/{novelId}/{chapterId}")
    public ResponseEntity<IPage<CommentDTO>> getComments(
            @PathVariable Long novelId,
            @PathVariable Long chapterId,
            @PageableDefault(sort = "createTime", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(commentService.getComments(novelId, chapterId, pageable));
    }

    @PostMapping("/newcomment/{novelId}/{chapterId}")
//    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CommentDTO> createComment(
            @PathVariable Long novelId,
            @PathVariable Long chapterId,
            @RequestBody @Valid CommentCreateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        User user = userDetails.getUser();
        CommentDTO comment = commentService.createComment(novelId, chapterId, request.content(), user);
        return ResponseEntity.status(HttpStatus.CREATED).body(comment);
    }

    // 请求参数封装
    public record CommentCreateRequest(
            @NotBlank @Size(max = 500) String content
    ) {
    }

    @DeleteMapping("/delete/{commentId}")
    public ResponseEntity<Void> deleteComment(@PathVariable Long commentId) {
        commentService.deleteComment(commentId);
        return ResponseEntity.noContent().build(); // 返回 204 No Content 表示删除成功
    }

}