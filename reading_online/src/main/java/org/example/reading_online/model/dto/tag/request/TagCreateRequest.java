package org.example.reading_online.model.dto.tag.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TagCreateRequest(
        @NotBlank(message = "标签名称不能为空")
        @Size(max = 50, message = "标签名称最长50个字符")
        String name,

        @Size(max = 200, message = "描述信息最长200个字符")
        String description
) {}