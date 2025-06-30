package org.example.reading_online.model.dto.category;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CategoryInfoDTO {
    private Integer code; // 分类编码
    private String name; // 原categoryName字段来源
    private String icon; // 分类图标
}