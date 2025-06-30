package org.example.reading_online.controller;


import org.example.reading_online.converter.TagConverter;
import org.example.reading_online.model.dto.tag.request.TagCreateRequest;
import org.example.reading_online.model.dto.tag.response.TagResponse;
import org.example.reading_online.model.pojo.Tag;
import org.example.reading_online.service.TagService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

import static org.example.reading_online.converter.TagConverter.toResponse;


@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
public class TagController {
    private final TagService tagService;

    @PostMapping
    public ResponseEntity<TagResponse> createTag(@RequestBody TagCreateRequest request) {
        Tag tag = tagService.createTag(request.name(), request.description());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(tag));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTag(@PathVariable Long id) {
        tagService.deleteTag(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<TagResponse> updateTag(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam String description) {
        Tag tag = tagService.updateTag(id, name, description);
        return ResponseEntity.ok(toResponse(tag));
    }

    @GetMapping
    public ResponseEntity<List<TagResponse>> getAllTags() {
        return ResponseEntity.ok(
                tagService.getAllTags().stream()
                        .map(TagConverter::toResponse)
                        .toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TagResponse> getTag(@PathVariable Long id) {
        return ResponseEntity.ok(toResponse(tagService.getTagById(id)));
    }
}