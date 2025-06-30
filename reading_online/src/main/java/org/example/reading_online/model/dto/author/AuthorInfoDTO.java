package org.example.reading_online.model.dto.author;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthorInfoDTO {
    private Long id; // 来自author表的主键[5](@ref)
    private String name; // 原authorName字段来源
    private String bio; // 新增作者简介字段
    private String avatarUrl; // 作者头像
}