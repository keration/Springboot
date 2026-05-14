package org.example.reading_online.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.*;
import org.example.reading_online.model.dto.Chapter.request.ChapterDTO;
import org.example.reading_online.model.dto.Chapter.response.ChapterContentDTO;
import org.example.reading_online.model.pojo.Chapter;
import java.util.List;
import java.util.Optional;

@Mapper
public interface ChapterMapper extends BaseMapper<Chapter> {
    @Update("UPDATE chapter SET chapter_order = #{sortOrder} WHERE id = #{chapterId}")
    void updateSortOrder(@Param("chapterId") Long chapterId,
                         @Param("sortOrder") Integer sortOrder);

    @Select("SELECT chapter_title FROM chapter WHERE id = #{chapterId}")
    String selectChapterTitleById(Long chapterId);

    @Select("SELECT * FROM chapter " +
            "WHERE novel_id = #{novelId} AND chapter_order = #{targetOrder} " +
            "ORDER BY id LIMIT 1")
    Optional<Chapter> selectAdjacentChapter(
            @Param("novelId") Long novelId,
            @Param("targetOrder") Integer targetOrder);

    @Select("SELECT chapter_title FROM chapter WHERE id = #{chapterId}")
    String selectChapterTitle(Long chapterId);

    Integer selectMaxSortOrder(@Param("novelId") Long novelId);

    @Insert({
            "<script>",
            "INSERT INTO chapter (novel_id, chapter_title, content, chapter_order) VALUES ",
            "<foreach collection='chapters' item='chapter' separator=','>",
            "(#{chapter.novelId}, #{chapter.chapterTitle}, #{chapter.content}, #{chapter.chapterOrder})",
            "</foreach>",
            "</script>"
    })
    void batchInsertChapters(@Param("chapters") List<Chapter> chapters);

    IPage<ChapterDTO> selectChaptersByNovelId(
            Page<Chapter> page,
            @Param("novelId") Long novelId
    );

    @Select("SELECT content FROM chapter WHERE novel_id = #{novelId} AND id = #{chapterId}")
    String selectContentByCompositeId(
            @Param("novelId") Long novelId,
            @Param("chapterId") Long chapterId
    );

    ChapterContentDTO selectFullChapter(@Param("novelId") Long novelId,
                                            @Param("chapterId") Long chapterId);
}
