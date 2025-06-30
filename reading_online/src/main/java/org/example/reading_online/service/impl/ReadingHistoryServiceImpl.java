package org.example.reading_online.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import lombok.RequiredArgsConstructor;
import org.example.reading_online.enums.ErrorCode;
import org.example.reading_online.exception.BusinessException;
import org.example.reading_online.mapper.ChapterMapper;
import org.example.reading_online.mapper.ReadingHistoryMapper;
import org.example.reading_online.model.dto.PageResult;
import org.example.reading_online.model.dto.ProgressUpdateDTO;
import org.example.reading_online.model.dto.novel.query.NovelQuery;
import org.example.reading_online.model.dto.novel.response.NovelDetailDTO;
import org.example.reading_online.model.pojo.ReadingHistory;
import org.example.reading_online.model.vo.ReadingHistoryVO;
import org.example.reading_online.service.ChapterService;
import org.example.reading_online.service.NovelService;
import org.example.reading_online.service.ReadingHistoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ReadingHistoryServiceImpl implements ReadingHistoryService {
    // 正确注入依赖
    private final ReadingHistoryMapper historyMapper;
    private final ChapterMapper chapterMapper;
    private final NovelService novelService;
    private final ChapterService chapterService; // 确保接口存在

    @Transactional
    @Override
    public void updateProgress(Long userId, ProgressUpdateDTO dto) {
        // 校验章节存在性
        if (chapterMapper.selectById(dto.chapterId()) == null) {
            throw new BusinessException(ErrorCode.CHAPTER_NOT_FOUND);
        }

        // 构建历史记录
        ReadingHistory history = ReadingHistory.builder()
                .userId(userId)
                .novelId(dto.novelId())
                .chapterId(dto.chapterId())
                .progress(dto.progress())
                .lastPosition(dto.lastPosition())
                .updateTime(LocalDateTime.now())
                .build();

        // 调用正确的Mapper方法
        int affected = historyMapper.insertOrUpdateByDuplicateKey(history);
        if (affected == 0) {
            throw new BusinessException(ErrorCode.PROGRESS_UPDATE_FAILED);
        }
    }

    @Override
    public PageResult<ReadingHistoryVO> getHistory(Long userId, Integer page, Integer size) {
        Page<ReadingHistory> pageInfo = Page.of(page, size);
        LambdaQueryWrapper<ReadingHistory> wrapper = new LambdaQueryWrapper<ReadingHistory>()
                .eq(ReadingHistory::getUserId, userId)
                .orderByDesc(ReadingHistory::getUpdateTime);

        Page<ReadingHistory> result = historyMapper.selectPage(pageInfo, wrapper);
        return PageResult.fromMPPage(result, this::convertToVO);
    }

    private ReadingHistoryVO convertToVO(ReadingHistory history) {
        // 构建小说标题查询条件
        NovelQuery novelQuery = new NovelQuery();
        novelQuery.setNovelId(history.getNovelId());

        // 动态分页查询
        IPage<NovelDetailDTO> novelPage = novelService.getNovelsByQuery(novelQuery, 1, 1);

        // 提取标题（带异常处理）
        String novelTitle = novelPage.getRecords().stream()
                .findFirst()
                .map(NovelDetailDTO::getTitle)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOVEL_NOT_FOUND));
        return new ReadingHistoryVO(
                history.getNovelId(),
                novelTitle,
                history.getChapterId(),
                chapterService.getChapterTitle(history.getChapterId()),
                history.getProgress(),
                history.getUpdateTime()
        );
    }
}