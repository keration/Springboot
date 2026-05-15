package org.example.reading_online.controller;

import lombok.RequiredArgsConstructor;
import org.example.reading_online.model.pojo.Novel;
import org.example.reading_online.security.config.CustomUserDetails;
import org.example.reading_online.service.BookshelfService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookshelves")
@RequiredArgsConstructor
public class BookshelfController {
    private final BookshelfService bookshelfService;

    @GetMapping("/categories")
    public ResponseEntity<Map<String, Long>> getCategoryStats(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(bookshelfService.getCategoryStats(userDetails.getUser().getId()));
    }

    @GetMapping
    public ResponseEntity<List<Novel>> getAllBooksInBookshelf(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(bookshelfService.getAllBooksInBookshelf(userDetails.getUser().getId()));
    }

    @PostMapping("/{novelId}")
    public ResponseEntity<Void> addToBookshelf(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long novelId) {
        bookshelfService.addToBookshelf(userDetails.getUser().getId(), novelId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{novelId}")
    public ResponseEntity<Void> removeFromBookshelf(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long novelId) {
        bookshelfService.removeFromBookshelf(userDetails.getUser().getId(), novelId);
        return ResponseEntity.noContent().build();
    }
}
