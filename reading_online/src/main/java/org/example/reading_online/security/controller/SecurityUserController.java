package org.example.reading_online.security.controller;

import org.example.reading_online.model.pojo.User;
import org.example.reading_online.security.dto.UserVO;
import org.example.reading_online.security.model.UserDetailsImpl;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class SecurityUserController {

    @GetMapping("/me")
    public UserVO getCurrentUser(
            @AuthenticationPrincipal UserDetailsImpl userDetails
    ) {
        User user = userDetails.getUser();
        return new UserVO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole()
        );
    }
}