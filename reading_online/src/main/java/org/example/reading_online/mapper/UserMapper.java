package org.example.reading_online.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.example.reading_online.model.pojo.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.example.reading_online.model.vo.CommentVO;

import java.util.Optional;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    @Select("SELECT COUNT(*) FROM user WHERE username = #{username}")
    int countByUsername(String username);

    Optional<User> findByUsername(@Param("username") String username);

    @Select("SELECT " +
            "id AS userId, " +
            "nickname, " +
            "avatar_url AS avatar, " +
            "score AS levelBadge " +
            "FROM user WHERE id = #{userId}")
    CommentVO.UserInfo selectUserInfo(@Param("userId") Long userId);
}
