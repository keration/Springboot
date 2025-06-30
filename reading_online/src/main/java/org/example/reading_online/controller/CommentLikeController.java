package org.example.reading_online.controller;

import lombok.RequiredArgsConstructor;
import org.example.reading_online.service.CommentLikeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/comments/{commentId}/likes")
@RequiredArgsConstructor
public class CommentLikeController {
    private final CommentLikeService likeService;

    @PostMapping
    public ResponseEntity<Void> likeComment(
            @RequestHeader("UserId") Long userId,
            @PathVariable Long commentId) {
        likeService.likeComment(userId, commentId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> cancelLike(
            @RequestHeader("UserId") Long userId,
            @PathVariable Long commentId) {
        likeService.cancelLike(userId, commentId);
        return ResponseEntity.noContent().build();
    }
}