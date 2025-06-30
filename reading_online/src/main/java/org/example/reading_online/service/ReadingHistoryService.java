package org.example.reading_online.service;

import org.example.reading_online.model.dto.PageResult;
import org.example.reading_online.model.dto.ProgressUpdateDTO;
import org.example.reading_online.model.vo.ReadingHistoryVO;

public interface ReadingHistoryService {
    void updateProgress(Long userId, ProgressUpdateDTO dto);
    PageResult<ReadingHistoryVO> getHistory(Long userId, Integer page, Integer size);
}