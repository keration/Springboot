package org.example.reading_online.model.pojo;
import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Range;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("reading_history")

public class ReadingHistory {
    @TableId(type = IdType.AUTO)
    private Long id;

    // 关联字段
    private Long userId;
    private Long novelId;
    private Long chapterId;

    // 阅读进度（百分比 0-100）
    @TableField("progress_percent")
    @Range(min = 0, max = 100)
    private Integer progress;

    // 最后阅读位置（字符位置）
    private Integer lastPosition;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @Version
    private Integer version; // 乐观锁
}
