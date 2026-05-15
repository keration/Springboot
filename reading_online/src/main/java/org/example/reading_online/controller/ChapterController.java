package org.example.reading_online.controller;

import lombok.RequiredArgsConstructor;
import org.example.reading_online.model.dto.chapter.response.ChapterContentDTO;
import org.example.reading_online.service.ChapterService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/chapters/{novelId}")
@RequiredArgsConstructor
public class ChapterController {
    private final ChapterService chapterService;

    @GetMapping("/{chapterId}/content")
    public ResponseEntity<ChapterContentDTO> getContent(
            @PathVariable Long novelId,
            @PathVariable Long chapterId) {
        ChapterContentDTO data = chapterService.getFullChapter(novelId, chapterId);
        return ResponseEntity.ok(data);
    }
}
