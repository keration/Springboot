package org.example.reading_online.handler;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;
import org.example.reading_online.model.dto.author.AuthorInfoDTO;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@MappedTypes(AuthorInfoDTO.class)
@MappedJdbcTypes(JdbcType.VARCHAR)
// 自定义类型处理器（假设数据库存储 JSON）
public class AuthorInfoTypeHandler extends BaseTypeHandler<AuthorInfoDTO> {
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, AuthorInfoDTO parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(i, JSON.toJSONString(parameter));
    }

    @Override
    public AuthorInfoDTO getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return parseJson(rs.getString(columnName));
    }

    @Override
    public AuthorInfoDTO getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return parseJson(rs.getString(columnIndex));
    }

    @Override
    public AuthorInfoDTO getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return parseJson(cs.getString(columnIndex));
    }

    // 统一处理空值反序列化
    private AuthorInfoDTO parseJson(String json) {
        return StringUtils.isBlank(json) ? null : JSON.parseObject(json, AuthorInfoDTO.class);
    }
}