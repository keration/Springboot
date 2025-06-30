package org.example.reading_online.mapper;

import org.apache.ibatis.annotations.*;
import org.example.reading_online.model.pojo.Author;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

public interface AuthorMapper extends BaseMapper<Author> {
    // AuthorMapper.java
    @Insert("INSERT INTO author(name) VALUES(#{name})")
    @Options(useGeneratedKeys = true, keyProperty = "id")  // 重点：获取作者自增ID
    void insertAuthor(Author author);

    @Select("SELECT id FROM author WHERE name = #{name}")
    Long getAuthorIdByName(String name);

    @Update("UPDATE author SET name = #{name} WHERE id = #{id}")
    int updateAuthorNameById(@Param("id") Long id, @Param("name") String name);
}




