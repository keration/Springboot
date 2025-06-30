package org.example.reading_online.model.pojo;

import com.baomidou.mybatisplus.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 评论表
 * @TableName comment
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("comment")
public class Comment {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("novel_id")
    private Long novelId;

    @TableField("chapter_id")
    private Long chapterId;

    private String content;
    private BigDecimal rating;

    @TableField("audit_status")
    private Integer auditStatus;

    @TableField("like_count")
    private Integer likeCount;

    @TableField(value = "create_time",fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField("hot_weight")
    private Double hotWeight;
}