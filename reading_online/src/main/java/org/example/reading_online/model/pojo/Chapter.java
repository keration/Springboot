package org.example.reading_online.model.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 
 * @TableName chapter
 */
@TableName(value ="chapter")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Chapter {
    /**
     * 
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 
     */
    @TableField(value = "novel_id")
    private Long novelId;

    /**
     * 
     */
    @TableField(value = "chapter_title")
    private String chapterTitle;

    /**
     * 
     */
    @TableField(value = "content")
    private String content;

    /**
     * 
     */
    @TableField(value = "chapter_order")
    private Integer chapterOrder;


}