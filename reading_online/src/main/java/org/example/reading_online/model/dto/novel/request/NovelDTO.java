package org.example.reading_online.model.dto.novel.request;

import lombok.Builder;
import lombok.Data;
import org.example.reading_online.model.pojo.Novel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
public class NovelDTO {
    private Long id;

    @NotBlank(message = "小说标题不能为空")
    private String title;

    @NotNull(message = "作者不能为空")
    private Long authorId;

    @NotBlank(message = "描述不能为空")
    private String description;

    private String coverUrl;

    @NotNull(message = "分类不能为空")
    private Long categoryId;

    private List<Long> tagIds;

    private Novel.Status status;
    private Integer wordCount;
}