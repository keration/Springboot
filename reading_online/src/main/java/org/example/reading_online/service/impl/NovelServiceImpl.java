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


import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.example.reading_online.enums.ErrorCode.NOVEL_NOT_FOUND;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class NovelServiceImpl extends ServiceImpl<NovelMapper, Novel> implements NovelService {
    // 依赖注入组件
    private final NovelMapper novelMapper;
    private final AuthorMapper authorMapper;
    private final ChapterMapper chapterMapper;
    private final AuthorService authorService;

    @Override
    public IPage<NovelDetailDTO> getNovelsByQuery(NovelQuery query, Integer page, Integer size) {
        // 1. 构建分页对象（MyBatis-Plus 页码从1开始）
        // 参数校验
        page = Optional.ofNullable(page).filter(p -> p >= 1).orElse(1);
//        size = Optional.ofNullable(size).map(s -> Math.min(100, s)).orElse(10);
        size = Optional.ofNullable(size).orElse(Integer.MAX_VALUE);

        Page<NovelDetailDTO> pageInfo = new Page<NovelDetailDTO>(page, size).setSearchCount(false);
        // 执行分页查询
        // 2. 动态构建查询条件
        MPJLambdaWrapper<Novel> wrapper = new MPJLambdaWrapper<>(Novel.class, "n")
                // 选择 Novel 表所有字段（自动映射到 DTO 同名属性）
                .selectAll(Novel.class)
                // 关联 Author 表字段并映射到 DTO 的 author 属性
                .selectAs(Author::getName, NovelDetailDTO::getAuthor) // 映射作者名到 DTO
                // 左连接 author 表（通过外键 author_id）
                .leftJoin(Author.class, "a",Author::getId, Novel::getAuthorId)
                .eq(query.getRecommend() != null, Novel::getRecommend, query.getRecommend())
                .eq(query.getIsNew() != null, Novel::getIsNew, query.getIsNew())
                .eq(query.getId() != null, Novel::getId, query.getId())
                .eq(query.getCategoryId() != null, Novel::getCategoryId, query.getCategoryId())
                // 动态查询条件
                .like(StringUtils.isNotBlank(query.getTitle()), Novel::getTitle, "%" + query.getTitle() + "%")
                .eq(StringUtils.isNotBlank(query.getCategoryId()), Novel::getCategoryId, query.getCategoryId())
                .apply(StringUtils.isNotBlank(query.getAuthor()),
                        "EXISTS (SELECT 1 FROM author a WHERE n.author_id = a.id AND a.name = {0})",
                        query.getAuthor())
                // 动态排序（需调整排序字段逻辑）
                .orderBy(true, query.isAsc(), Novel::getWordCount);
        IPage<NovelDetailDTO> resultPage = novelMapper.selectJoinPage(pageInfo, NovelDetailDTO.class, wrapper);
        PageHelper.clearPage();
        return resultPage;
    }


    // 获取推荐小说
    @Override
    public IPage<NovelDetailDTO> getNovelsByRecommend(Boolean recommend, Page<Novel> pageParam) {
        int page = (int) pageParam.getCurrent();
        int size = (int) pageParam.getSize();
        NovelQuery query = NovelQuery.builder()
                            .recommend(true)
//                            .orderField("rating")  // 假设推荐按评分排序
                            .asc(false)
                            .build();
        return getNovelsByQuery(query, page, size);
    }

    // 获取新书
    @Override
    public IPage<NovelDetailDTO> getNovelsByNew(Boolean isNew , Page<Novel> pageParam) {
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
        // 从Page对象提取分页参数
        int page = (int) pageParam.getCurrent();
        int size = (int) pageParam.getSize();
        // 构建查询参数对象
        NovelQuery query = NovelQuery.builder()
                .categoryId(categoryId.toString()) // 将分类ID注入查询条件
                .build();

        // 复用现有动态查询逻辑
        return getNovelsByQuery(query, page, size);
    }


    @Transactional(rollbackFor = Exception.class)// 添加事务管理
    @Override
    public void saveNovelWithChapters(Novel novel, List<Chapter> chapters) {
        if (chapters == null || chapters.isEmpty()) {
            throw new IllegalArgumentException("章节内容不能为空");
        }
        // 保存小说基本信息
        novelMapper.insertNovel(novel);
        // 设置章节关联的小说ID
        chapters.forEach(chapter ->
                chapter.setNovelId(novel.getId())
        );
        // 批量插入章节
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
        @Transactional(readOnly = true)
        @Override
        public IPage<ChapterDTO> getChaptersByNovelId(Long novelId, Page<Chapter> pageParam) {
            // 构建查询条件
            LambdaQueryWrapper<Chapter> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Chapter::getNovelId, novelId)
                    .orderByAsc(Chapter::getChapterOrder);  // 排序规则
            // 执行分页查询（MyBatis-Plus自动处理分页）
            IPage<Chapter> chapterPage = chapterMapper.selectPage(pageParam, queryWrapper);
            // 转换为DTO分页对象
            return chapterPage.convert(this::convertToDTO);
        }

        private ChapterDTO convertToDTO(Chapter chapter) {
            // 实体到DTO的映射逻辑
            return ChapterDTO.builder()
                    .id(chapter.getId())
                    .chapterTitle(chapter.getChapterTitle())
                    .chapterOrder(chapter.getChapterOrder())
                    .build();
        }

   @Transactional
@Override
public NovelDetailDTO updateNovel(Long id, NovelUpdateDTO dto) {
    // 使用 IService 的 getById 方法
    Novel novel = getById(id);
    if (novel == null) throw new BusinessException(NOVEL_NOT_FOUND);

    // 更新小说基本信息字段
    if (dto.getTitle() != null) {
        novel.setTitle(dto.getTitle());
    }
    if (dto.getCoverImage() != null) {
        novel.setCoverImage(dto.getCoverImage());
    }
    // 新增：更新是否推荐字段
    if (dto.getRecommend() != null) {
        novel.setRecommend(dto.getRecommend());
    }
    // 新增：更新是否新书字段
    if (dto.getIsNew() != null) {
        novel.setIsNew(dto.getIsNew());
    }

    // 执行小说信息更新
    updateById(novel);

    // 更新作者名称（如果提供了）
    if (dto.getAuthorName() != null) {
        Long authorId = novel.getAuthorId();
        Author author = authorMapper.selectById(authorId);
        if (author != null) {
            author.setName(dto.getAuthorName());
            authorMapper.updateById(author);
        }
    }

    // 查询最新的作者信息并构建返回 DTO
    Author updatedAuthor = authorMapper.selectById(novel.getAuthorId());
    return NovelDetailDTO.builder()
            .title(novel.getTitle())
            .author(updatedAuthor)
            .coverImage(novel.getCoverImage())
            .recommend(novel.getRecommend())  // 返回 recommend 字段
            .isNew(novel.getIsNew())          // 返回 isNew 字段
            .build();
}


    // NovelServiceImpl.java
    @Transactional(rollbackFor = Exception.class)
    @Override
    public NovelDetailDTO createNovelWithAuthor(NovelCreateDTO dto) {
        // 检查作者是否存在
        String authorName = dto.getAuthorName().trim();  // 确保 DTO 中有此字段
        String title = dto.getTitle().trim();
        String coverImage = dto.getCoverImage();

        Long authorId = authorMapper.getAuthorIdByName(authorName);
        // 作者不存在时插入
        if (authorId == null) {
            Author newAuthor = new Author();
            newAuthor.setName(authorName);
            authorMapper.insertAuthor(newAuthor);  // 插入后newAuthor.getId()自动填充
            authorId = newAuthor.getId();
        }
        // 插入小说并关联作者ID
        Novel novel = new Novel();
        novel.setTitle(title);
        novel.setAuthorId(authorId);
        novel.setCoverImage(coverImage);
        novel.setStartTime(LocalDateTime.now());
        novelMapper.insertNovel(novel);  // 插入后novel.getId()自动填充

        return new NovelDetailDTO()
                .setTitle(novel.getTitle())
                .setCoverImage(novel.getCoverImage())
                .setStartTime(novel.getStartTime());
//                .setCategoryId(novel.getCategoryId());
    }


    @Override
    public Page<Novel> searchNovels(String keyword, Integer page, Integer size) {
        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            List<Long> authorIds = authorService.getAuthorIdsByName(keyword);

            wrapper.and(wq -> wq
                    .like(Novel::getTitle, keyword)  // 保留标题搜索
                    .or()
                    .in(!authorIds.isEmpty(), Novel::getAuthorId, authorIds) // 通过作者ID查询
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
