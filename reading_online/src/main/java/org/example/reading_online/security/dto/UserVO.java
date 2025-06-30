package org.example.reading_online.security.dto;

import org.example.reading_online.model.pojo.User;

public record UserVO(
        Long id,
        String username,
        String email,
        User.Role role
) {}