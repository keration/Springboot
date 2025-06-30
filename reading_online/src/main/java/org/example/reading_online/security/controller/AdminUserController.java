package org.example.reading_online.security.controller;


import org.example.reading_online.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')") // 仅管理员可访问
public class AdminUserController {
    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @PutMapping("/{userId}/role")
    public void updateUserRole(
            @PathVariable Long userId,
            @RequestParam String role
    ) {
        userService.updateUserRole(userId, role);
    }
}