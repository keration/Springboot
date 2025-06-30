package org.example.reading_online.model.dto.author;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.URL;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthorCreateDTO {
    @NotBlank(message = "作者名称不能为空")
    @Pattern(regexp = "^[\\u4e00-\\u9fa5a-zA-Z0-9]{1,20}$",
            message = "作者名称格式不正确")
    private String name;

    @NotBlank(message = "性别不能为空")
    @Pattern(regexp = "^(male|female)$", message = "性别格式不正确")
    private String gender;

    @NotBlank(message = "简介不能为空")
    @Size(max = 100, message = "简介最多100个字符")
    private String bio;

    @URL(message = "头像URL格式不正确")
    private String avatarUrl;
}