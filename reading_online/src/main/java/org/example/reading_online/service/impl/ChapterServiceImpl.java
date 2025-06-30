package org.example.reading_online.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import org.example.reading_online.mapper.ChapterMapper;
import org.example.reading_online.model.dto.Chapter.request.ChapterDTO;
import org.example.reading_online.model.dto.Chapter.response.ChapterContentDTO;
import org.example.reading_online.model.pojo.Chapter;
import org.example.reading_online.service.ChapterService;
import org.springframework.stereotype.Service;

@Service
public class ChapterServiceImpl extends ServiceImpl<ChapterMapper, Chapter> implements ChapterService {

    @Override
    public String getChapterTitle(Long chapterId) {
        return "";
    }
    @Deprecated
    public String getContent(Long novelId, Long chapterId) {
        return baseMapper.selectContentByCompositeId(novelId, chapterId);
    }

    @Override
    public ChapterContentDTO getFullChapter(Long novelId, Long chapterId) {
        // 1. 调用 Mapper 获取完整数据
        ChapterContentDTO chapterDTO =  baseMapper.selectFullChapter(novelId, chapterId);

        // 2. 空值处理（可选）
        if (chapterDTO == null) {
            throw new RuntimeException("章节不存在");  // 或返回默认值
        }

        return chapterDTO;
    }

}