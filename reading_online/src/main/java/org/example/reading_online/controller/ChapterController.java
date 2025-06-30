package org.example.reading_online.controller;

import lombok.RequiredArgsConstructor;
import org.example.reading_online.model.dto.Chapter.response.ChapterContentDTO;
import org.example.reading_online.service.ChapterService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/chapter/{novelId}")
@RequiredArgsConstructor
public class ChapterController {
    private final ChapterService chapterService;

    @GetMapping("/{chapterId}/content")
    public ResponseEntity<?> getContent(
            @PathVariable Long novelId,
            @PathVariable Long chapterId) {
        ChapterContentDTO data = chapterService.getFullChapter(novelId, chapterId);
        return ResponseEntity.ok(data);
}
}