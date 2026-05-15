package org.example.reading_online.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.reading_online.model.pojo.Comment;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
    Page<Comment> selectCommentPage(@Param("page") Page<Comment> page,
                                    @Param("novelId") Long novelId,
                                    @Param("chapterId") Long chapterId);

    @org.apache.ibatis.annotations.Select("SELECT AVG(rating) FROM comment WHERE novel_id = #{novelId} AND rating IS NOT NULL")
    Double selectAverageRatingByNovelId(@Param("novelId") Long novelId);
}