package org.example.reading_online.model.dto.novel.response;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.example.reading_online.handler.AuthorInfoTypeHandler;
import org.example.reading_online.model.dto.author.AuthorInfoDTO;
import org.example.reading_online.model.pojo.Author;
import org.example.reading_online.model.pojo.Novel;

import java.time.LocalDateTime;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@TableName(autoResultMap = true)
public class NovelDetailDTO {
    private String title;
    @TableField(value = "author", typeHandler = AuthorInfoTypeHandler.class)
    private Author author;
    private String categoryId;
    private String coverImage;
    private String description;
    private Novel.Status status;
    private Integer wordCount;
    private LocalDateTime StartTime;
    private Boolean isNew;      // 新增字段
    private Boolean recommend;  // 可能已有该字段
    //    private List<TagDTO> tags;
}