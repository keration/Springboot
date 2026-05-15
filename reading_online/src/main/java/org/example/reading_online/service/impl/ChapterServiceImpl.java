package org.example.reading_online.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import org.example.reading_online.enums.ErrorCode;
import org.example.reading_online.exception.BusinessException;
import org.example.reading_online.mapper.ChapterMapper;
import org.example.reading_online.model.dto.chapter.response.ChapterContentDTO;
import org.example.reading_online.model.pojo.Chapter;
import org.example.reading_online.service.ChapterService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChapterServiceImpl extends ServiceImpl<ChapterMapper, Chapter> implements ChapterService {

    @Override
    @Transactional(readOnly = true)
    public String getChapterTitle(Long chapterId) {
        Chapter chapter = getById(chapterId);
        if (chapter == null) {
            throw new BusinessException(ErrorCode.CHAPTER_NOT_FOUND);
        }
        return chapter.getChapterTitle();
    }

    @Deprecated
    @Transactional(readOnly = true)
    public String getContent(Long novelId, Long chapterId) {
        return baseMapper.selectContentByCompositeId(novelId, chapterId);
    }

    @Override
    @Transactional(readOnly = true)
    public ChapterContentDTO getFullChapter(Long novelId, Long chapterId) {
        ChapterContentDTO chapterDTO = baseMapper.selectFullChapter(novelId, chapterId);

        if (chapterDTO == null) {
            throw new BusinessException(ErrorCode.CHAPTER_NOT_FOUND);
        }

        return chapterDTO;
    }
}
