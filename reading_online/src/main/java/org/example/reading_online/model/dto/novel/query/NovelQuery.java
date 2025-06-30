package org.example.reading_online.model.dto.novel.query;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PUBLIC)
    @Data
    @Builder
    public class NovelQuery {
        // 模糊查询字段
        private String title;
        private Long id;
        private Long novelId;

        // 精确匹配字段
        private String author;
        private String categoryId;

        private Boolean recommend;  // 是否推荐
        private Boolean isNew;    // 是否新书
    // 分页参数
    @Builder.Default @Min(1)
    private Integer page = 1;

    @Builder.Default @Max(100)
    private Integer size = 10;

    // 时间范围
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;



    // 排序字段（示例）
    @Builder.Default
        private String sortField = "+word_count";
        private boolean asc = false;
    }

