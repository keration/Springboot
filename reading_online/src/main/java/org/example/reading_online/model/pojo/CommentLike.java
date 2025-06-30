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
@TableName("comment_like")

//点赞记录
public class CommentLike {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long commentId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}