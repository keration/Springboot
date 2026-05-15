package org.example.reading_online.controller;

import lombok.RequiredArgsConstructor;
import org.example.reading_online.security.config.CustomUserDetails;
import org.example.reading_online.service.CommentLikeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/comments/{commentId}/likes")
@RequiredArgsConstructor
public class CommentLikeController {
    private final CommentLikeService likeService;

    @PostMapping
    public ResponseEntity<Void> likeComment(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long commentId) {
        likeService.likeComment(userDetails.getUser().getId(), commentId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping
    public ResponseEntity<Void> cancelLike(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long commentId) {
        likeService.cancelLike(userDetails.getUser().getId(), commentId);
        return ResponseEntity.noContent().build();
    }
}
