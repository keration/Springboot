package org.example.reading_online.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.reading_online.model.pojo.Bookshelf;

import java.util.List;

@Mapper

public interface BookshelfMapper extends BaseMapper<Bookshelf> {

    // 选择性插入
    int insertSelective(Bookshelf bookshelf);

    // 根据用户ID和小说ID删除
    int deleteByUserIdAndNovelId(@Param("userId") Long userId, @Param("novelId") Long novelId);

    // 分页查询用户书架
//    default IPage<Bookshelf> selectUserBookshelfPage(Page<Bookshelf> page, Long userId) {
//        LambdaQueryWrapper<Bookshelf> query = new LambdaQueryWrapper<>();
//        query.eq(userId != null, Bookshelf::getUserId, userId)
//                .eq(Bookshelf::getIsDeleted, 0);
//        return selectPage(page, query);
//    }

    @Select("SELECT novel_id FROM user_bookshelf WHERE user_id = #{userId}")
    List<Long> selectBookIdsByUserId(Long userId);
}