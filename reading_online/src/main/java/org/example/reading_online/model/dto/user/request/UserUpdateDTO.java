package org.example.reading_online.model.dto.user.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.example.reading_online.model.pojo.User;

@Data
public class UserUpdateDTO {
    @Size(min = 2, max = 20, message = "昵称长度2-20个字符")
    private String nickname;

    private User.Gender gender;

    @Email(message = "邮箱格式不正确")
    private String email;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
}