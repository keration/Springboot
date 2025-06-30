package org.example.reading_online.model.dto.user.request;

import jakarta.validation.constraints.*;

/**
 * 用户注册请求数据传输对象
 *
 * @param username  登录用户名（唯一标识，注册后不可修改）
 * @param password 登录密码
 * @param email    绑定邮箱（用于找回密码等）
 */
public record UserRegisterDTO(
        // 用户名（唯一标识，对应数据库 nickname 字段）
        @NotBlank(message = "用户名不能为空")
        @Size(min = 3, max = 20, message = "用户名长度需在3到20个字符之间")
        @Pattern(
                regexp = "^[a-zA-Z0-9_\\-\\u4e00-\\u9fa5]+$",
                message = "用户名仅支持中英文、数字、下划线和减号"
        )
        String username,

        @NotBlank(message = "密码不能为空")
        @Size(min = 8, max = 20, message = "密码长度需在8到20个字符之间")
        @Pattern(
                regexp = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*?&.#]).+$",
                message = "密码需包含字母、数字和至少1个特殊字符（@$!%*?&.#）"
        )
        String password,

        @NotBlank(message = "邮箱不能为空")
        @Email(message = "邮箱格式无效（示例：user@example.com）")
        @Size(max = 100, message = "邮箱长度不能超过100字符")
        String email,

        @Size(max = 20)
        String nickname // 显示昵称（可选）
) {}