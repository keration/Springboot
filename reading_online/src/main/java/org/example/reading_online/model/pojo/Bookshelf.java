package org.example.reading_online.model.pojo;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("user_bookshelf")

public class Bookshelf {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long novelId;

    // 书架分类功能扩展
    private String category;

    // 收藏时间
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    // 置顶功能
    private Boolean isTop = false;

    // 软删除标记
    @TableLogic
    private Boolean deleted = false;
}
