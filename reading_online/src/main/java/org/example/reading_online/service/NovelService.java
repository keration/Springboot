package org.example.reading_online.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.example.reading_online.model.dto.Chapter.request.ChapterDTO;
import org.example.reading_online.model.dto.PageResult;
import org.example.reading_online.model.dto.category.CategoryQueryDTO;
import org.example.reading_online.model.dto.novel.query.NovelQuery;
import org.example.reading_online.model.dto.novel.request.NovelCreateDTO;
import org.example.reading_online.model.dto.novel.request.NovelUpdateDTO;
import org.example.reading_online.model.dto.novel.response.NovelDetailDTO;
import org.example.reading_online.model.pojo.Chapter;
import org.example.reading_online.model.pojo.Novel;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

public interface NovelService extends IService<Novel> {
    @Transactional(readOnly = true)
    IPage<NovelDetailDTO> getNovelsByQuery(
            NovelQuery query,
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer size);

    IPage<NovelDetailDTO> getNovelsByRecommend(Boolean recommend, Page<Novel> pageParam);

    IPage<NovelDetailDTO> getNovelsByNew(Boolean New, Page<Novel> pageParam);

    IPage<NovelDetailDTO> getNovelsByCategory(Integer categoryId, Page<Novel> pageParam);

    void saveNovelWithChapters(Novel novel, List<Chapter> chapters);

    IPage<NovelDetailDTO> getNovelById(Long novelId, Page<Novel> pageParam);

    IPage<ChapterDTO> getChaptersByNovelId(Long novelId, Page<Chapter> pageParam);


    @Transactional
    NovelDetailDTO updateNovel(Long id, NovelUpdateDTO dto);


//    @Transactional
//    NovelDetailDTO createNovel(NovelCreateDTO dto);

    // NovelServiceImpl.java
    @Transactional(rollbackFor = Exception.class)
    NovelDetailDTO createNovelWithAuthor(NovelCreateDTO dto);

    Page<Novel> searchNovels(String keyword, Integer page, Integer size);

    Page<Novel> getNovelsByCategory(CategoryQueryDTO dto);
}