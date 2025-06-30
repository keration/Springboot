package org.example.reading_online.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import lombok.RequiredArgsConstructor;
import org.example.reading_online.enums.ErrorCode;
import org.example.reading_online.exception.BusinessException;
import org.example.reading_online.mapper.BookshelfMapper;
import org.example.reading_online.mapper.NovelMapper;
import org.example.reading_online.model.pojo.Bookshelf;
import org.example.reading_online.model.pojo.Novel;
import org.example.reading_online.service.BookshelfService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.print.Book;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookshelfServiceImpl implements BookshelfService {
    private final BookshelfMapper bookshelfMapper;
    private final NovelMapper novelMapper;

    @Transactional
    @Override
    public void addToBookshelf(Long userId, Long novelId) {
        // 1. 校验小说存在性
        Novel novel = novelMapper.selectById(novelId);
        if (novel == null) {
            throw new BusinessException(ErrorCode.NOVEL_NOT_FOUND);
        }

        // 2. 防止重复收藏
        boolean exists = bookshelfMapper.exists(
                new LambdaQueryWrapper<Bookshelf>()
                        .eq(Bookshelf::getUserId, userId)
                        .eq(Bookshelf::getNovelId, novelId)
                        .eq(Bookshelf::getDeleted, false)
        );
        if (exists) {
            throw new BusinessException(ErrorCode.BOOKSHELF_DUPLICATE);
        }

        // 3. 创建书架记录
        Bookshelf bookshelf = Bookshelf.builder()
                .userId(userId)
                .novelId(novelId)
                .category("默认")
                .build();
        bookshelfMapper.insert(bookshelf);
    }

    @Override
public void removeFromBookshelf(Long userId, Long novelId) {
    // 示例逻辑：根据用户ID和小说ID删除书架记录
    bookshelfMapper.deleteByUserIdAndNovelId(userId, novelId);
}
    @Override
public List<Novel> getAllBooksInBookshelf(Long userId) {
    // 获取书架中的小说 ID 列表
    List<Long> bookIds = bookshelfMapper.selectBookIdsByUserId(userId);

    if (CollectionUtils.isEmpty(bookIds)) {
        return Collections.emptyList();
    }

    // 过滤掉无效 ID（如 0）
    List<Long> validBookIds = bookIds.stream()
                                     .filter(id -> id != null && id > 0)
                                     .toList();

    if (validBookIds.isEmpty()) {
        return Collections.emptyList();
    }

    return novelMapper.selectBooksByIds(validBookIds);
}

    @Override
    public Map<String, Long> getCategoryStats(Long userId) {
        return bookshelfMapper.selectList(
                        new LambdaQueryWrapper<Bookshelf>()
                                .select(Bookshelf::getCategory)
                                .eq(Bookshelf::getUserId, userId)
                                .eq(Bookshelf::getDeleted, false)
                ).stream()
                .collect(Collectors.groupingBy(
                        Bookshelf::getCategory,
                        Collectors.counting()
                ));
    }
}