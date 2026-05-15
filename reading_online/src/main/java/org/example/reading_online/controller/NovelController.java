package org.example.reading_online.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.reading_online.model.dto.chapter.request.ChapterDTO;
import org.example.reading_online.model.dto.PageResult;
import org.example.reading_online.model.dto.category.CategoryQueryDTO;
import org.example.reading_online.model.dto.novel.query.NovelQuery;
import org.example.reading_online.model.dto.novel.request.NovelCreateDTO;
import org.example.reading_online.model.dto.novel.request.NovelUpdateDTO;
import org.example.reading_online.model.dto.novel.response.NovelDetailDTO;
import org.example.reading_online.model.pojo.Chapter;
import org.example.reading_online.model.pojo.Novel;
import org.example.reading_online.service.NovelService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@RestController
@RequestMapping("/api/novels")
@RequiredArgsConstructor
public class NovelController {

    private final NovelService novelService;

    private static final Pattern CHAPTER_PATTERN = Pattern.compile(
            "第([零一二三四五六七八九十百千万\\d]+)章[\\s　]+([^\\n]+?)(?=\\s*第[\\d零一二三四五六七八九十百千万]+章|\\n|$)"
    );

    @GetMapping
    public ResponseEntity<IPage<NovelDetailDTO>> getNovels(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) Boolean recommend,
            @RequestParam(defaultValue = "1") @Min(1) Integer page,
            @RequestParam(defaultValue = "10") @Max(100) Integer size) {

        NovelQuery query = NovelQuery.builder()
                .title(title)
                .author(author)
                .categoryId(categoryId)
                .recommend(recommend)
                .build();

        IPage<NovelDetailDTO> result = novelService.getNovelsByQuery(query, page, size);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/featured")
    public ResponseEntity<IPage<NovelDetailDTO>> getFeaturedNovels(
            @RequestParam(defaultValue = "1") @Min(1) Integer page,
            @RequestParam(defaultValue = "10") @Max(100) Integer size
    ) {
        return ResponseEntity.ok(novelService.getNovelsByRecommend(true, page, size));
    }

    @GetMapping("/new")
    public ResponseEntity<IPage<NovelDetailDTO>> getNewNovels(
            @RequestParam(name = "new", defaultValue = "true") Boolean isNew,
            @RequestParam(defaultValue = "1") @Min(1) Integer page,
            @RequestParam(defaultValue = "10") @Max(100) Integer size) {
        return ResponseEntity.ok(novelService.getNovelsByNew(isNew, page, size));
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<IPage<NovelDetailDTO>> getNovelsByCategory(
            @PathVariable Integer categoryId,
            @RequestParam(defaultValue = "1") @Min(1) Integer page,
            @RequestParam(defaultValue = "10") @Max(100) Integer size
    ) {
        return ResponseEntity.ok(novelService.getNovelsByCategory(categoryId, page, size));
    }

    @PostMapping
    public ResponseEntity<NovelDetailDTO> createNovel(
            @RequestPart("dto") @Valid NovelCreateDTO dto) {
        NovelDetailDTO newNovel = novelService.createNovelWithAuthor(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(newNovel);
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> uploadNovel(
            @RequestParam("file") MultipartFile file,
            @RequestParam("coverFile") MultipartFile coverFile,
            @RequestParam("title") String title,
            @RequestParam("authorName") String authorName,
            @RequestParam("description") String description) {

        try {
            String content = new String(file.getBytes(), StandardCharsets.UTF_8);
            List<Chapter> chapters = parseChapters(content);
            novelService.uploadNovel(title, description, authorName, coverFile, chapters);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } catch (IOException e) {
            log.error("文件上传失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    private List<Chapter> parseChapters(String content) {
        if (content == null || content.trim().isEmpty()) {
            return new ArrayList<>();
        }

        List<Chapter> chapters = new ArrayList<>();
        Matcher matcher = CHAPTER_PATTERN.matcher(content);
        int currentOrder = 1;

        while (matcher.find()) {
            if (chapters.isEmpty() && matcher.start() > 0) {
                String preface = content.substring(0, matcher.start()).trim();
                if (!preface.isEmpty()) {
                    chapters.add(buildChapter(0, "", "前言", preface));
                }
            }

            if (matcher.groupCount() < 2) continue;

            String chNum = matcher.group(1);
            String title = matcher.group(2).trim();
            if (title.isEmpty()) continue;

            int chapterStart = matcher.end();
            int chapterEnd = findNextChapterStart(matcher, content);
            String chapterContent = content.substring(chapterStart, Math.min(chapterEnd, content.length())).trim();

            chapters.add(buildChapter(currentOrder++, chNum, title, chapterContent));
        }

        if (chapters.isEmpty()) {
            chapters.add(buildChapter(0, "", "前言", content));
        }

        return chapters;
    }

    private int findNextChapterStart(Matcher matcher, String content) {
        Matcher nextMatcher = CHAPTER_PATTERN.matcher(content);
        if (nextMatcher.find(matcher.end())) {
            return nextMatcher.start();
        }
        return content.length();
    }

    private Chapter buildChapter(int order, String number, String title, String content) {
        Chapter chapter = new Chapter();
        chapter.setChapterOrder(order);
        chapter.setChapterTitle(number.isEmpty() ? title : "第" + number + "章 " + title);
        chapter.setContent(content);
        return chapter;
    }

    @GetMapping("/{novelId:[0-9]+}")
    public ResponseEntity<IPage<NovelDetailDTO>> getNovelById(
            @PathVariable Long novelId,
            @RequestParam(defaultValue = "1") @Min(1) Integer page,
            @RequestParam(defaultValue = "10") @Max(100) Integer size) {
        return ResponseEntity.ok(novelService.getNovelById(novelId, page, size));
    }

    @GetMapping("/{novelId}/chapters")
    public ResponseEntity<IPage<ChapterDTO>> getChaptersByNovelId(
            @PathVariable Long novelId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "100") int size) {

        Page<Chapter> pageParam = new Page<>(page, size);
        pageParam.addOrder(OrderItem.asc("chapter_order"));

        IPage<ChapterDTO> chapters = novelService.getChaptersByNovelId(novelId, pageParam);
        return ResponseEntity.ok().body(chapters);
    }

    @PutMapping("/{id}")
    public ResponseEntity<NovelDetailDTO> updateNovel(
            @PathVariable Long id,
            @RequestBody @Valid NovelUpdateDTO dto) {
        NovelDetailDTO updatedNovel = novelService.updateNovel(id, dto);
        return ResponseEntity.ok(updatedNovel);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNovel(@PathVariable Long id) {
        novelService.removeById(id);
        return ResponseEntity.noContent().build();
    }

    @Data
    public static class PageQueryDTO {
        private Integer page = 1;
        private Integer size = 10;
        private String keyword;
    }

    @GetMapping("/search")
    public ResponseEntity<PageResult<Novel>> searchNovels(PageQueryDTO query) {
        Page<Novel> novelPage = novelService.searchNovels(query.getKeyword(), query.getPage(), query.getSize());
        return ResponseEntity.ok(PageResult.fromMPPage(novelPage));
    }

    @GetMapping("/category")
    public ResponseEntity<IPage<Novel>> getByCategory(
            @RequestParam Long categoryId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size
    ) {
        CategoryQueryDTO dto = new CategoryQueryDTO();
        dto.setCategoryId(categoryId);
        dto.setPage(page);
        dto.setSize(size);
        return ResponseEntity.ok(novelService.getNovelsByCategory(dto));
    }
}
