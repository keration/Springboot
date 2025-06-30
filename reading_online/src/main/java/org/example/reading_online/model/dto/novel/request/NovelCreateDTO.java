package org.example.reading_online.model.dto.novel.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor // 必须有无参构造函数
@AllArgsConstructor
@Data
public class NovelCreateDTO {
    @NotBlank(message = "小说标题不能为空")
    private String title;
    @NotBlank(message = "作者名不能为空")
    private String authorName;

    private String description;

    private String coverImage;

}