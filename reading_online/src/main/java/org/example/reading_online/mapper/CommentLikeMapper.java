package org.example.reading_online.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import org.example.reading_online.model.pojo.CommentLike;

@Mapper
public interface CommentLikeMapper extends BaseMapper<CommentLike> {
    @Update("UPDATE comment SET like_count = like_count + 1 WHERE id = #{commentId}")
    void incrementLikeCount(@Param("commentId") Long commentId);

    @Update("UPDATE comment SET like_count = like_count - 1 WHERE id = #{commentId}")
    void decrementLikeCount(@Param("commentId") Long commentId);
}