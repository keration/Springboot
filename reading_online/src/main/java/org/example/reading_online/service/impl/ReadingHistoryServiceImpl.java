package org.example.reading_online.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import lombok.RequiredArgsConstructor;
import org.example.reading_online.enums.ErrorCode;
import org.example.reading_online.exception.BusinessException;
import org.example.reading_online.mapper.ChapterMapper;
import org.example.reading_online.mapper.NovelMapper;
import org.example.reading_online.mapper.ReadingHistoryMapper;
import org.example.reading_online.model.dto.PageResult;
import org.example.reading_online.model.dto.ProgressUpdateDTO;
import org.example.reading_online.model.pojo.Chapter;
import org.example.reading_online.model.pojo.Novel;
import org.example.reading_online.model.pojo.ReadingHistory;
import org.example.reading_online.model.vo.ReadingHistoryVO;
import org.example.reading_online.service.ReadingHistoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReadingHistoryServiceImpl implements ReadingHistoryService {
    private final ReadingHistoryMapper historyMapper;
    private final ChapterMapper chapterMapper;
    private final NovelMapper novelMapper;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateProgress(Long userId, ProgressUpdateDTO dto) {
        if (chapterMapper.selectById(dto.chapterId()) == null) {
            throw new BusinessException(ErrorCode.CHAPTER_NOT_FOUND);
        }

        ReadingHistory history = ReadingHistory.builder()
                .userId(userId)
                .novelId(dto.novelId())
                .chapterId(dto.chapterId())
                .progress(dto.progress())
                .lastPosition(dto.lastPosition())
                .updateTime(LocalDateTime.now())
                .build();

        int affected = historyMapper.insertOrUpdateByDuplicateKey(history);
        if (affected == 0) {
            throw new BusinessException(ErrorCode.PROGRESS_UPDATE_FAILED);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<ReadingHistoryVO> getHistory(Long userId, Integer page, Integer size) {
        Page<ReadingHistory> pageInfo = Page.of(page, size);
        LambdaQueryWrapper<ReadingHistory> wrapper = new LambdaQueryWrapper<ReadingHistory>()
                .eq(ReadingHistory::getUserId, userId)
                .orderByDesc(ReadingHistory::getUpdateTime);

        Page<ReadingHistory> result = historyMapper.selectPage(pageInfo, wrapper);

        List<Long> novelIds = result.getRecords().stream()
                .map(ReadingHistory::getNovelId)
                .distinct()
                .collect(Collectors.toList());

        List<Long> chapterIds = result.getRecords().stream()
                .map(ReadingHistory::getChapterId)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, String> novelTitleMap = novelIds.isEmpty() ? Collections.emptyMap() :
                novelMapper.selectBatchIds(novelIds).stream()
                        .collect(Collectors.toMap(Novel::getId, Novel::getTitle, (a, b) -> a));

        Map<Long, String> chapterTitleMap = chapterIds.isEmpty() ? Collections.emptyMap() :
                chapterMapper.selectBatchIds(chapterIds).stream()
                        .collect(Collectors.toMap(Chapter::getId, Chapter::getChapterTitle, (a, b) -> a));

        return PageResult.fromMPPage(result, history -> new ReadingHistoryVO(
                history.getNovelId(),
                novelTitleMap.getOrDefault(history.getNovelId(), "未知小说"),
                history.getChapterId(),
                chapterTitleMap.getOrDefault(history.getChapterId(), "未知章节"),
                history.getProgress(),
                history.getUpdateTime()
        ));
    }
}
