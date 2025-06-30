package org.example.reading_online.controller;

import lombok.RequiredArgsConstructor;
import org.example.reading_online.service.BookshelfService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/bookshelf")
@RequiredArgsConstructor
public class BookshelfController {
    private final BookshelfService bookshelfService;
    @GetMapping("/categories")
    public ResponseEntity<Map<String, Long>> getCategoryStats(
            @RequestHeader("UserId") Long userId) {
        return ResponseEntity.ok(bookshelfService.getCategoryStats(userId));
    }

    @GetMapping
    public ResponseEntity<?> getAllBooksInBookshelf(
            @RequestHeader("UserId") Long userId) {
        return ResponseEntity.ok(bookshelfService.getAllBooksInBookshelf(userId));
    }

    @PostMapping("/{novelId}")
    public ResponseEntity<Void> addToBookshelf(
            @RequestHeader("UserId") Long userId,
            @PathVariable Long novelId) {
        bookshelfService.addToBookshelf(userId, novelId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{novelId}")
    public ResponseEntity<Void> removeFromBookshelf(
            @RequestHeader("UserId") Long userId,
            @PathVariable Long novelId) {
        bookshelfService.removeFromBookshelf(userId, novelId);
        return ResponseEntity.noContent().build();
    }


}