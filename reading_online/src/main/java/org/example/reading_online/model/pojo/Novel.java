package org.example.reading_online.model.pojo;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.ibatis.type.JdbcType;
import org.example.reading_online.handler.TextTypeHandler;
import org.example.reading_online.model.dto.tag.TagDTO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 小说实体类
 * 对应数据库novel表
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName(value = "novel", autoResultMap = true)
public class Novel {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("title")
    private String title;

    // 数据库字段：作者ID（对应主键）
    @TableField("author_id")
    private Long authorId;

    // 非数据库字段，通过关联查询获取
    @TableField(exist = false)
//    private AuthorInfoDTO author;
    private Author author;

    @TableField(value = "category_id")
    private String categoryId;

    @TableField(exist = false)
    private List<TagDTO> tags;

    // 数据库字段映射（下划线命名转驼峰）
    @TableField("cover_image")
    private String coverImage;

    @TableField(value = "description")
    private String description;


    @TableField("status")
    private Status status;

    @TableField("word_count")
    private Integer wordCount;

    @TableField("recommend")
    private Boolean recommend;
    // 是否推荐
    @TableField("new")
    private Boolean isNew;

    @TableField(value = "start_time")
    private LocalDateTime startTime;

    // 章节列表（非数据库字段）
    @TableField(exist = false)
    private List<Chapter> chapters;

    /**
     * 小说状态枚举
     * SERIALIZING-连载中
     * COMPLETED-已完结
     */
    public enum Status {
        SERIALIZING("SERIALIZING"),
        COMPLETED("COMPLETED");

        @EnumValue  // 标注在字段上
        private final String code;

        Status(String code) {
            this.code = code;
        }
    }

    // 乐观锁版本号字段
    @Version
    @TableField("version")
    private Integer version;
}