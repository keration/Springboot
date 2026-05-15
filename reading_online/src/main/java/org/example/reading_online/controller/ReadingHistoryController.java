package org.example.reading_online.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.reading_online.model.dto.PageResult;
import org.example.reading_online.model.dto.ProgressUpdateDTO;
import org.example.reading_online.model.vo.ReadingHistoryVO;
import org.example.reading_online.security.config.CustomUserDetails;
import org.example.reading_online.service.ReadingHistoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reading-histories")
@RequiredArgsConstructor
public class ReadingHistoryController {
    private final ReadingHistoryService historyService;

    @PutMapping("/progress")
    public ResponseEntity<Void> updateProgress(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody ProgressUpdateDTO dto) {
        historyService.updateProgress(userDetails.getUser().getId(), dto);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<PageResult<ReadingHistoryVO>> getHistory(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return ResponseEntity.ok(historyService.getHistory(userDetails.getUser().getId(), page, size));
    }
}
