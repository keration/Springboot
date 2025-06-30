package org.example.reading_online.model.pojo;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.apache.ibatis.type.EnumTypeHandler;
import org.apache.ibatis.type.JdbcType;

import java.util.Arrays;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)  // 支持链式调用
@TableName(value = "author", autoResultMap = true)
public class Author {
    // 主键字段
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    // 作者名字段
    private String name;

    // 性别枚举字段（合并到实体类内部）
    @TableField(value = "gender",
            jdbcType = JdbcType.VARCHAR,
            typeHandler = EnumTypeHandler.class)
    private Gender gender;

    // 简介字段
    private String bio;

    // 头像链接字段（驼峰自动映射）
    private String avatarUrl;

    // 内部枚举类
    // 内部枚举类（需要实现 IEnum 接口）
    public enum Gender implements IEnum<String> {
        MALE("MALE"),
        FEMALE("FEMALE");

        @EnumValue  // 标记数据库存储值（必须与数据库实际值一致）
        private final String dbValue;

        Gender(String dbValue) {
            this.dbValue = dbValue;
        }

        // 实现 IEnum 接口的 getValue() 方法
        @Override
        public String getValue() {
            return this.dbValue;
        }

        // 添加反序列化支持（处理前端传参）
        @JsonCreator
        public static Gender fromDbValue(String dbValue) {
            return Arrays.stream(values())
                    .filter(e -> e.dbValue.equalsIgnoreCase(dbValue))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("无效的性别参数"));
        }

        // 序列化时返回数据库存储值
        @JsonValue
        public String getDbValue() {
            return dbValue;
        }
    }
}