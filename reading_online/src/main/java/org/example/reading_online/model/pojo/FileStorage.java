package org.example.reading_online.model.pojo;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("file_storage")  // 对应数据库表名
public class FileStorage {
    @TableId(type = IdType.AUTO)  // 自增主键
    private Long id;

    private String storagePath;    // 文件存储路径（如 "oss-novel/covers/2023/10/abc.jpg"）
    private String fileName;      // 服务器生成的文件名（UUID 风格）
    private String originalName;  // 用户上传的原始文件名
    private String fileType;      // 文件类型（如 "image/jpeg", "text/plain"）
    private Long userId;          // 上传用户ID

    @TableField(fill = FieldFill.INSERT)       // 插入时自动填充
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE) // 更新时自动填充
    private LocalDateTime updateTime;
}