package org.example.reading_online.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.base.MPJBaseMapper;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.apache.ibatis.annotations.*;
import org.example.reading_online.model.dto.novel.query.NovelQuery;
import org.example.reading_online.model.dto.novel.response.NovelDetailDTO;
import org.example.reading_online.model.pojo.Novel;

import java.awt.print.Book;
import java.util.List;

@Mapper
// NovelMapper.java

public interface NovelMapper extends MPJBaseMapper<Novel> {

    IPage<NovelDetailDTO> selectJoinPage(
            @Param("page") Page<NovelDetailDTO> page,
            @Param(Constants.WRAPPER) MPJLambdaWrapper<Novel> wrapper
    );

    Long selectJoinCount(@Param(Constants.WRAPPER) MPJLambdaWrapper<Novel> wrapper);

    // 插入小说并返回自增ID (需配置 useGeneratedKeys)
    @Insert("INSERT INTO novel(title, author_id,description,cover_image,start_time) VALUES(#{title}, #{authorId},#{description}, #{coverImage},#{startTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")  // 关键配置：获取自增ID
    void insertNovel(Novel novel);

    @Select("SELECT COUNT(*) FROM novel WHERE category_id = #{categoryId}")
    Long countByCategory(@Param("categoryId") Long categoryId);

    @Select("SELECT * FROM novel WHERE category_id = #{categoryId} LIMIT #{offset}, #{size}")
    List<Novel> selectByCategory(
            @Param("categoryId") Long categoryId,
            @Param("offset") Long offset,
            @Param("size") Integer size
    );
    List<Novel> selectBooksByIds(@Param("bookIds") List<Long> bookIds);


}