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
import org.example.reading_online.mapper.AuthorMapper;
import org.example.reading_online.mapper.NovelMapper;
import org.example.reading_online.model.dto.Chapter.request.ChapterDTO;
import org.example.reading_online.model.dto.PageResult;
import org.example.reading_online.model.dto.category.CategoryQueryDTO;
import org.example.reading_online.model.dto.novel.query.NovelQuery;
import org.example.reading_online.model.dto.novel.request.NovelCreateDTO;
import org.example.reading_online.model.dto.novel.request.NovelUpdateDTO;
import org.example.reading_online.model.dto.novel.response.NovelDetailDTO;
import org.example.reading_online.model.pojo.Author;
import org.example.reading_online.model.pojo.Chapter;
import org.example.reading_online.model.pojo.Novel;
import org.example.reading_online.service.AuthorService;
import org.example.reading_online.service.NovelService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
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

@Slf4j
@RestController
@RequestMapping("/api/novel")
@RequiredArgsConstructor
public class NovelController {

    private final NovelMapper novelMapper;
    private final AuthorMapper authorMapper;


    private final NovelService novelService;
    private final AuthorService authorService;

    @GetMapping("/all")
    public ResponseEntity<IPage<NovelDetailDTO>> getAllNovels(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "2147483647") Integer size) { // Integer.MAX_VALUE=2147483647
        NovelQuery query = NovelQuery.builder().build(); // 空查询条件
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

        // 构建查询参数对象
        NovelQuery query = NovelQuery.builder()
                .title(title)
                .author(author)
                .categoryId(categoryId)
                .recommend(recommend)
                .build();

        // 执行动态分页查询
        IPage<NovelDetailDTO> result = novelService.getNovelsByQuery(query, page, size);
        return ResponseEntity.ok(result);
    }

    // 推荐小说接口
    @GetMapping("/featured")
    public ResponseEntity<IPage<NovelDetailDTO>> getFeaturedNovels(
            @RequestParam(defaultValue = "1") Boolean recommend,
            @RequestParam(defaultValue = "1") @Min(1) Integer page,
            @RequestParam(defaultValue = "10") @Max(100) Integer size
    ) {
        Page<Novel> pageParam = new Page<>(page, size);
        return ResponseEntity.ok(novelService.getNovelsByRecommend(recommend, pageParam));
    }

    // 新书接口
    @GetMapping("/new")
    public ResponseEntity<IPage<NovelDetailDTO>> getNewNovels(
            @RequestParam(name = "new", defaultValue = "true") Boolean isNew, // 正确映射参数名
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

    //书籍上传
    @Transactional
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> uploadNovel(
            @RequestParam("file") MultipartFile file,
            @RequestParam("coverFile") MultipartFile coverFile, // 新增封面图
            @RequestParam("title") String title,
            @RequestParam("authorName") String authorName,
            @RequestParam("description") String description) {

        try {
            String content = new String(file.getBytes(), StandardCharsets.UTF_8);
            List<Chapter> chapters = parseChapters(content);

            Novel novel = new Novel();
            novel.setTitle(title.trim());
            novel.setDescription(description.trim());
            novel.setIsNew(true);

            Long authorId = authorMapper.getAuthorIdByName(authorName);
            if (authorId == null) {
                Author newAuthor = new Author();
                newAuthor.setName(authorName);
                authorMapper.insertAuthor(newAuthor);  // 插入后newAuthor.getId()自动填充
                authorId = newAuthor.getId();
            }

            novel.setAuthorId(authorId);
            if (!coverFile.isEmpty()) {
    String originalFilename = coverFile.getOriginalFilename();
    String fileExtension = "";
    if (originalFilename != null && originalFilename.contains(".")) {
        fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
    }

    // 获取封面图字节流并编码为 Base64
    String base64Image = "data:image/" + fileExtension.substring(1) + ";base64," +
                         Base64.getEncoder().encodeToString(coverFile.getBytes());

    // 直接存入小说对象中
    novel.setCoverImage(base64Image);
}


            // 插入小说
            novel.setStartTime(LocalDateTime.now());
            // 补充作者信息
            if (authorId != null) {
                Author author = authorService.getById(authorId);
                novel.setAuthor(author);
            }

            novelService.saveNovelWithChapters(novel, chapters);

            return ResponseEntity.ok("上传成功");
        } catch (IOException e) {
            return ResponseEntity.status(500).body("系统错误：" + e.getMessage());
        }
    }


    // 章节匹配正则表达式（预编译）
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
            end = content.length(); // 修正非法值
        }
        if (start < 0 || start >= end) {
            return ""; // 非法起始位置返回空字符串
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
            return content.length(); // 返回合法值而不是
        }
        Matcher nextMatcher = CHAPTER_PATTERN.matcher(content);
        if (nextMatcher.find(nextStart)) {
            return nextMatcher.start();
        }
        return content.length(); // 没有下个章节时返回全文末尾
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

    //根据id查询
    @GetMapping("/{novelId:[0-9]+}")
    public ResponseEntity<IPage<NovelDetailDTO>> getNovelById(
            @PathVariable Long novelId,
            @RequestParam(defaultValue = "1") @Min(1) Integer page,
            @RequestParam(defaultValue = "10") @Max(100) Integer size) {
        Page<Novel> pageParam = new Page<>(page, size);
        return ResponseEntity.ok(novelService.getNovelById(novelId, pageParam));
    }

    //id获取章节列表
    @GetMapping("/{novelId}/chapters")
    public ResponseEntity<IPage<ChapterDTO>> getChaptersByNovelId(
            @PathVariable Long novelId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "2000") int size) {

        Page<Chapter> pageParam = new Page<>(page, size);
        pageParam.addOrder(OrderItem.asc("chapter_order"));

        IPage<ChapterDTO> chapters = novelService.getChaptersByNovelId(novelId, pageParam);
        return ResponseEntity.ok()
                .body(chapters);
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