package org.example.reading_online.model.dto.novel.request;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.Version;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class NovelUpdateDTO {
    private String title;
    private String authorName;
    private String coverImage;
    private String description;
    private Boolean recommend;
    private Boolean isNew;
    @Version
    @TableField("version")
    private Integer version;

}