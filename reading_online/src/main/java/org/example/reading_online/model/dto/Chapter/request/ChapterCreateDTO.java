package org.example.reading_online.model.dto.Chapter.request;


import jakarta.validation.constraints.*;

public record ChapterCreateDTO(
        @NotNull(message = "小说ID不能为空")
        Long novelId,

        @NotBlank(message = "章节标题不能为空")
        @Size(max = 100, message = "标题最长100字符")
        String chapterTitle,

        @NotBlank(message = "内容不能为空")
        @Size(min = 100, max = 20000, message = "内容长度需在100-20000字符之间")
        String content,

        @Min(value = 0, message = "排序号不能小于0")
        Integer sortOrder
) {}