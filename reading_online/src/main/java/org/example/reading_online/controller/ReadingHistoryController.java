package org.example.reading_online.controller;

import jakarta.validation.Valid;
import lombok.*;
import org.example.reading_online.model.dto.PageResult;
import org.example.reading_online.model.dto.ProgressUpdateDTO;
import org.example.reading_online.model.vo.ReadingHistoryVO;
import org.example.reading_online.service.ReadingHistoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reading-history")
@RequiredArgsConstructor
public class ReadingHistoryController {
    private final ReadingHistoryService historyService;

    @PutMapping("/progress")
    public ResponseEntity<Void> updateProgress(
            @RequestHeader("UserId") Long userId,
            @Valid @RequestBody ProgressUpdateDTO dto) {
        historyService.updateProgress(userId, dto);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<PageResult<ReadingHistoryVO>> getHistory(
            @RequestHeader("UserId") Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return ResponseEntity.ok(historyService.getHistory(userId, page, size));
    }
}