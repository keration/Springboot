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
import org.example.reading_online.exception.BusinessException;
import org.example.reading_online.model.dto.Chapter.request.ChapterDTO;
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
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.example.reading_online.enums.ErrorCode.NOVEL_NOT_FOUND;

@Slf4j
@RestController
@RequestMapping("/api/novel")
@RequiredArgsConstructor
public class NovelController {

    private final NovelService novelService;

    @GetMapping("/all")
    public ResponseEntity<IPage<NovelDetailDTO>> getAllNovels(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        NovelQuery query = NovelQuery.builder().build();
        IPage<NovelDetailDTO> result = novelService.getNovelsByQuery(query, page, size);
        return ResponseEntity.ok(result);
    }

    @GetMapping(value = {"", "/"})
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
            @RequestParam(defaultValue = "1") Boolean recommend,
            @RequestParam(defaultValue = "1") @Min(1) Integer page,
            @RequestParam(defaultValue = "10") @Max(100) Integer size
    ) {
        Page<Novel> pageParam = new Page<>(page, size);
        return ResponseEntity.ok(novelService.getNovelsByRecommend(recommend, pageParam));
    }

    @GetMapping("/new")
    public ResponseEntity<IPage<NovelDetailDTO>> getNewNovels(
            @RequestParam(name = "new", defaultValue = "true") Boolean isNew,
            @RequestParam(defaultValue = "1") @Min(1) Integer page,
            @RequestParam(defaultValue = "10") @Max(100) Integer size) {
        Page<Novel> pageParam = new Page<>(page, size);
        return ResponseEntity.ok(novelService.getNovelsByNew(isNew, pageParam));
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<IPage<NovelDetailDTO>> getNovelsByCategory(
            @PathVariable Integer categoryId,
            @RequestParam(defaultValue = "1") @Min(1) Integer page,
            @RequestParam(defaultValue = "10") @Max(100) Integer size
    ) {
        Page<Novel> pageParam = new Page<>(page, size);
        return ResponseEntity.ok(
                novelService.getNovelsByCategory(categoryId, pageParam)
        );
    }

    @PostMapping
    public ResponseEntity<NovelDetailDTO> createNovel(
            @RequestPart("dto") @Valid NovelCreateDTO dto) {
        NovelDetailDTO newNovel = novelService.createNovelWithAuthor(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(newNovel);
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> uploadNovel(
            @RequestParam("file") MultipartFile file,
            @RequestParam("coverFile") MultipartFile coverFile,
            @RequestParam("title") String title,
            @RequestParam("authorName") String authorName,
            @RequestParam("description") String description) {

        try {
            String content = new String(file.getBytes(), StandardCharsets.UTF_8);
            List<Chapter> chapters = parseChapters(content);

            novelService.uploadNovel(title, description, authorName, coverFile, chapters);

            return ResponseEntity.ok("上传成功");
        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new BusinessException(NOVEL_NOT_FOUND);
        }
    }

    private static final Pattern CHAPTER_PATTERN = Pattern.compile(
            "第([零一二三四五六七八九十百千万\\d]+)章[\\s　]+([^\\n]+?)(?=\\s*第[\\d零一二三四五六七八九十百千万]+章|\\n|$)"
    );

    private List<Chapter> parseChapters(String content) {
        if (isContentEmpty(content)) {
            return new ArrayList<>();
        }

        List<Chapter> chapters = new ArrayList<>();
        Matcher matcher = CHAPTER_PATTERN.matcher(content);
        int prevContentEnd = 0;
        int currentOrder = 1;

        while (matcher.find()) {
            handlePrefaceIfAny(content, matcher, chapters);
            if (!isValidMatch(matcher, currentOrder, chapters)) {
                currentOrder++;
                continue;
            }

            String chNum = matcher.group(1);
            String title = matcher.group(2).trim();

            if (title.isEmpty()) {
                log.warn("章节标题为空：{}", matcher.group());
                chapters.add(createErrorChapter(currentOrder++, "章节标题为空"));
                continue;
            }

            int chapterStart = matcher.end();
            int chapterEnd = getNextMatchStart(matcher, content);

            String chapterContent = extractChapterContent(content, chapterStart, chapterEnd);

            Chapter chapter = buildChapter(currentOrder++, chNum, title, chapterContent);
            chapters.add(chapter);
            prevContentEnd = matcher.end();
        }

        handleRemainingContent(content, prevContentEnd, chapters);
        fallbackIfNoChapters(chapters, content);

        return chapters;
    }

    private boolean isContentEmpty(String content) {
        if (content == null || content.trim().isEmpty()) {
            log.warn("文件内容为空");
            return true;
        }
        return false;
    }

    private void handlePrefaceIfAny(String content, Matcher matcher, List<Chapter> chapters) {
        if (chapters.isEmpty() && matcher.start() > 0) {
            String preface = content.substring(0, matcher.start()).trim();
            if (!preface.isEmpty()) {
                chapters.add(createPreface(preface));
            }
        }
    }

    private boolean isValidMatch(Matcher matcher, int order, List<Chapter> chapters) {
        if (matcher.groupCount() < 2) {
            log.warn("章节匹配失败：{}", matcher.group());
            chapters.add(createErrorChapter(order, "格式错误：" + matcher.group()));
            return false;
        }
        return true;
    }

    private String extractChapterContent(String content, int start, int end) {
        if (end == -1 || end > content.length()) {
            end = content.length();
        }
        if (start < 0 || start >= end) {
            return "";
        }
        return content.substring(start, end).trim();
    }

    private Chapter buildChapter(int order, String number, String title, String content) {
        Chapter chapter = new Chapter();
        chapter.setChapterOrder(order);
        chapter.setChapterTitle("第" + number + "章 " + title);
        chapter.setContent(content);
        return chapter;
    }

    private void handleRemainingContent(String content, int prevContentEnd, List<Chapter> chapters) {
        if (prevContentEnd < content.length()) {
            String remaining = content.substring(prevContentEnd).trim();
            if (!remaining.isEmpty()) {
                if (!chapters.isEmpty()) {
                    Chapter last = chapters.getLast();
                    last.setContent(last.getContent() + "\n\n" + remaining);
                } else {
                    chapters.add(createPreface(remaining));
                }
            }
        }
    }

    private void fallbackIfNoChapters(List<Chapter> chapters, String content) {
        if (chapters.isEmpty()) {
            chapters.add(createPreface(content));
            log.info("全文无有效章节，已作为前言导入");
        }
    }

    private int getNextMatchStart(Matcher matcher, String content) {
        int nextStart = matcher.end();
        if (nextStart >= content.length()) {
            return content.length();
        }
        Matcher nextMatcher = CHAPTER_PATTERN.matcher(content);
        if (nextMatcher.find(nextStart)) {
            return nextMatcher.start();
        }
        return content.length();
    }

    private Chapter createPreface(String content) {
        Chapter chapter = new Chapter();
        chapter.setChapterOrder(0);
        chapter.setChapterTitle("前言");
        chapter.setContent(content);
        return chapter;
    }

    private Chapter createErrorChapter(int order, String errorMsg) {
        Chapter chapter = new Chapter();
        chapter.setChapterOrder(order);
        chapter.setChapterTitle("解析错误章节");
        chapter.setContent("错误详情：" + errorMsg);
        return chapter;
    }

    @GetMapping("/{novelId:[0-9]+}")
    public ResponseEntity<IPage<NovelDetailDTO>> getNovelById(
            @PathVariable Long novelId,
            @RequestParam(defaultValue = "1") @Min(1) Integer page,
            @RequestParam(defaultValue = "10") @Max(100) Integer size) {
        Page<Novel> pageParam = new Page<>(page, size);
        return ResponseEntity.ok(novelService.getNovelById(novelId, pageParam));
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
        return ResponseEntity.ok().build();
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
        return ResponseEntity.ok(PageResult.from(novelPage));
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
