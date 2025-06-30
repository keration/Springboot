package org.example.reading_online.model.dto.user.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import org.example.reading_online.model.pojo.User;

@Data
public class UserCreateDTO {
    @NotBlank(message = "用户名不能为空")
    @Size(min = 4, max = 20, message = "用户名长度4-20个字符")
    private String username;

    @NotBlank(message = "昵称不能为空")
    @Size(min = 2, max = 20, message = "昵称长度2-20个字符")
    private String nickname;

    @NotNull(message = "性别不能为空")
    private User.Gender gender;

    @Email(message = "邮箱格式不正确")
    private String email;

    private String phone;
    private String password;
}