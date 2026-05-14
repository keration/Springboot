package org.example.reading_online.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.reading_online.exception.BusinessException;
import org.example.reading_online.mapper.AuthorMapper;
import org.example.reading_online.mapper.ChapterMapper;
import org.example.reading_online.mapper.NovelMapper;
import org.example.reading_online.model.dto.Chapter.request.ChapterDTO;
import org.example.reading_online.model.dto.category.CategoryQueryDTO;
import org.example.reading_online.model.dto.novel.query.NovelQuery;
import org.example.reading_online.model.dto.novel.request.NovelCreateDTO;
import org.example.reading_online.model.dto.novel.request.NovelUpdateDTO;
import org.example.reading_online.model.dto.novel.response.NovelDetailDTO;
import org.example.reading_online.model.pojo.*;
import org.example.reading_online.service.AuthorService;
import org.example.reading_online.service.NovelService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

import static org.example.reading_online.enums.ErrorCode.NOVEL_NOT_FOUND;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class NovelServiceImpl extends ServiceImpl<NovelMapper, Novel> implements NovelService {
    private final NovelMapper novelMapper;
    private final AuthorMapper authorMapper;
    private final ChapterMapper chapterMapper;
    private final AuthorService authorService;

    @Override
    public IPage<NovelDetailDTO> getNovelsByQuery(NovelQuery query, Integer page, Integer size) {
        page = Optional.ofNullable(page).filter(p -> p >= 1).orElse(1);
        size = Optional.ofNullable(size).map(s -> Math.min(100, s)).orElse(10);

        Page<NovelDetailDTO> pageInfo = new Page<NovelDetailDTO>(page, size).setSearchCount(false);
        MPJLambdaWrapper<Novel> wrapper = new MPJLambdaWrapper<>(Novel.class, "n")
                .selectAll(Novel.class)
                .selectAs(Author::getName, NovelDetailDTO::getAuthor)
                .leftJoin(Author.class, "a", Author::getId, Novel::getAuthorId)
                .eq(query.getRecommend() != null, Novel::getRecommend, query.getRecommend())
                .eq(query.getIsNew() != null, Novel::getIsNew, query.getIsNew())
                .eq(query.getId() != null, Novel::getId, query.getId())
                .eq(query.getCategoryId() != null, Novel::getCategoryId, query.getCategoryId())
                .like(StringUtils.isNotBlank(query.getTitle()), Novel::getTitle, query.getTitle())
                .eq(StringUtils.isNotBlank(query.getCategoryId()), Novel::getCategoryId, query.getCategoryId())
                .apply(StringUtils.isNotBlank(query.getAuthor()),
                        "EXISTS (SELECT 1 FROM author a WHERE n.author_id = a.id AND a.name = {0})",
                        query.getAuthor())
                .orderBy(true, query.isAsc(), Novel::getWordCount);
        IPage<NovelDetailDTO> resultPage = novelMapper.selectJoinPage(pageInfo, NovelDetailDTO.class, wrapper);
        PageHelper.clearPage();
        return resultPage;
    }

    @Override
    public IPage<NovelDetailDTO> getNovelsByRecommend(Boolean recommend, Page<Novel> pageParam) {
        int page = (int) pageParam.getCurrent();
        int size = (int) pageParam.getSize();
        NovelQuery query = NovelQuery.builder()
                            .recommend(true)
                            .asc(false)
                            .build();
        return getNovelsByQuery(query, page, size);
    }

    @Override
    public IPage<NovelDetailDTO> getNovelsByNew(Boolean isNew, Page<Novel> pageParam) {
        int page = (int) pageParam.getCurrent();
        int size = (int) pageParam.getSize();
        NovelQuery query = NovelQuery.builder()
                .isNew(true)
                .startTime(LocalDateTime.now().minusDays(30))
                .sortField("+word_count")
                .asc(false)
                .build();
        return getNovelsByQuery(query, page, size);
    }

    @Override
    public IPage<NovelDetailDTO> getNovelsByCategory(Integer categoryId, Page<Novel> pageParam) {
        int page = (int) pageParam.getCurrent();
        int size = (int) pageParam.getSize();
        NovelQuery query = NovelQuery.builder()
                .categoryId(categoryId.toString())
                .build();
        return getNovelsByQuery(query, page, size);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveNovelWithChapters(Novel novel, List<Chapter> chapters) {
        if (chapters == null || chapters.isEmpty()) {
            throw new IllegalArgumentException("章节内容不能为空");
        }
        novelMapper.insertNovel(novel);
        chapters.forEach(chapter -> chapter.setNovelId(novel.getId()));
        chapterMapper.batchInsertChapters(chapters);
    }

    @Override
    public IPage<NovelDetailDTO> getNovelById(Long novelId, Page<Novel> pageParam) {
        int page = (int) pageParam.getCurrent();
        int size = (int) pageParam.getSize();
        NovelQuery query = new NovelQuery();
        query.setId(novelId);
        return getNovelsByQuery(query, page, size);
    }

    @Override
    public IPage<ChapterDTO> getChaptersByNovelId(Long novelId, Page<Chapter> pageParam) {
        LambdaQueryWrapper<Chapter> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Chapter::getNovelId, novelId)
                .orderByAsc(Chapter::getChapterOrder);
        IPage<Chapter> chapterPage = chapterMapper.selectPage(pageParam, queryWrapper);
        return chapterPage.convert(this::convertToDTO);
    }

    private ChapterDTO convertToDTO(Chapter chapter) {
        return ChapterDTO.builder()
                .id(chapter.getId())
                .chapterTitle(chapter.getChapterTitle())
                .chapterOrder(chapter.getChapterOrder())
                .build();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public NovelDetailDTO updateNovel(Long id, NovelUpdateDTO dto) {
        Novel novel = getById(id);
        if (novel == null) throw new BusinessException(NOVEL_NOT_FOUND);

        if (dto.getTitle() != null) {
            novel.setTitle(dto.getTitle());
        }
        if (dto.getCoverImage() != null) {
            novel.setCoverImage(dto.getCoverImage());
        }
        if (dto.getRecommend() != null) {
            novel.setRecommend(dto.getRecommend());
        }
        if (dto.getIsNew() != null) {
            novel.setIsNew(dto.getIsNew());
        }

        updateById(novel);

        if (dto.getAuthorName() != null) {
            Long authorId = novel.getAuthorId();
            Author author = authorMapper.selectById(authorId);
            if (author != null) {
                author.setName(dto.getAuthorName());
                authorMapper.updateById(author);
            }
        }

        Author updatedAuthor = authorMapper.selectById(novel.getAuthorId());
        return NovelDetailDTO.builder()
                .title(novel.getTitle())
                .author(updatedAuthor)
                .coverImage(novel.getCoverImage())
                .recommend(novel.getRecommend())
                .isNew(novel.getIsNew())
                .build();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public NovelDetailDTO createNovelWithAuthor(NovelCreateDTO dto) {
        String authorName = dto.getAuthorName().trim();
        String title = dto.getTitle().trim();
        String coverImage = dto.getCoverImage();

        Long authorId = authorMapper.getAuthorIdByName(authorName);
        if (authorId == null) {
            Author newAuthor = new Author();
            newAuthor.setName(authorName);
            authorMapper.insertAuthor(newAuthor);
            authorId = newAuthor.getId();
        }
        Novel novel = new Novel();
        novel.setTitle(title);
        novel.setAuthorId(authorId);
        novel.setCoverImage(coverImage);
        novel.setStartTime(LocalDateTime.now());
        novelMapper.insertNovel(novel);

        return new NovelDetailDTO()
                .setTitle(novel.getTitle())
                .setCoverImage(novel.getCoverImage())
                .setStartTime(novel.getStartTime());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void uploadNovel(String title, String description, String authorName, MultipartFile coverFile, List<Chapter> chapters) {
        try {
            Novel novel = new Novel();
            novel.setTitle(title.trim());
            novel.setDescription(description.trim());
            novel.setIsNew(true);

            Long authorId = authorMapper.getAuthorIdByName(authorName);
            if (authorId == null) {
                Author newAuthor = new Author();
                newAuthor.setName(authorName);
                authorMapper.insertAuthor(newAuthor);
                authorId = newAuthor.getId();
            }

            novel.setAuthorId(authorId);
            if (coverFile != null && !coverFile.isEmpty()) {
                String originalFilename = coverFile.getOriginalFilename();
                String fileExtension = "";
                if (originalFilename != null && originalFilename.contains(".")) {
                    fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
                }
                String base64Image = "data:image/" + fileExtension.substring(1) + ";base64," +
                        Base64.getEncoder().encodeToString(coverFile.getBytes());
                novel.setCoverImage(base64Image);
            }

            novel.setStartTime(LocalDateTime.now());
            if (authorId != null) {
                Author author = authorService.getById(authorId);
                novel.setAuthor(author);
            }

            saveNovelWithChapters(novel, chapters);
        } catch (IOException e) {
            throw new RuntimeException("封面图片处理失败", e);
        }
    }

    @Override
    public Page<Novel> searchNovels(String keyword, Integer page, Integer size) {
        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            List<Long> authorIds = authorService.getAuthorIdsByName(keyword);

            wrapper.and(wq -> wq
                    .like(Novel::getTitle, keyword)
                    .or()
                    .in(!authorIds.isEmpty(), Novel::getAuthorId, authorIds)
            );
        }

        return this.page(new Page<>(page, size), wrapper);
    }

    @Override
    public Page<Novel> getNovelsByCategory(CategoryQueryDTO dto) {
        Page<Novel> page = new Page<>(dto.getPage(), dto.getSize());

        LambdaQueryWrapper<Novel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Novel::getCategoryId, dto.getCategoryId())
                .orderByDesc(Novel::getStartTime);

        return novelMapper.selectPage(page, queryWrapper);
    }
}
