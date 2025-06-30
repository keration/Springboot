package org.example.reading_online.model.dto;


import jakarta.validation.constraints.*;

public record ProgressUpdateDTO(
        @NotNull(message = "小说ID不能为空")
        Long novelId,

        @NotNull(message = "章节ID不能为空")
        Long chapterId,

        @Min(value = 0, message = "进度最小值0")
        @Max(value = 100, message = "进度最大值100")
        Integer progress,

        @Min(value = 0, message = "阅读位置不能为负")
        Integer lastPosition
) {}