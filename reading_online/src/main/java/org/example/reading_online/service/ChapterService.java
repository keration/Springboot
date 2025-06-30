package org.example.reading_online.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.example.reading_online.model.dto.Chapter.response.ChapterContentDTO;
import org.example.reading_online.model.pojo.Chapter;


public interface ChapterService extends IService<Chapter> {

    String getChapterTitle(Long chapterId);

    String getContent(Long novelId, Long chapterId);

    ChapterContentDTO getFullChapter(Long novelId, Long chapterId);
}