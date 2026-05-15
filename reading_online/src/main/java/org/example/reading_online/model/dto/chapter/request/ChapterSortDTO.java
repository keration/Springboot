package org.example.reading_online.model.dto.chapter.request;



import jakarta.validation.constraints.NotNull;
import java.util.List;

public record ChapterSortDTO(
        @NotNull(message = "小说ID不能为空")
        Long novelId,

        @NotNull(message = "排序列表不能为空")
        List<Long> chapterIds
) {}