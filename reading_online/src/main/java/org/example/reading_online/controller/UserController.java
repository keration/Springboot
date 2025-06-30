package org.example.reading_online.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.reading_online.model.dto.ResponseDTO;
import org.example.reading_online.model.dto.user.request.UserCreateDTO;
import org.example.reading_online.model.dto.user.request.UserDTO;
import org.example.reading_online.model.dto.user.request.UserRegisterDTO;
import org.example.reading_online.model.dto.user.request.UserUpdateDTO;
import org.example.reading_online.model.dto.user.response.UserResponse;
import org.example.reading_online.model.pojo.User;
import org.example.reading_online.security.config.CustomUserDetails;
import org.example.reading_online.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/auth")
@Validated
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<ResponseDTO<UserResponse>> registerUser(
            @Valid @RequestBody UserRegisterDTO userDTO) {
        try {
            log.info("注册请求: username={}", userDTO.username());

            User newUser = userService.registerUser(userDTO);
            UserResponse response = convertToUserResponse(newUser);

            log.info("用户注册成功: username={}", newUser.getUsername());
            return ResponseEntity.ok(
                    ResponseDTO.success("注册成功", response)
            );
        } catch (BadCredentialsException e) {
            log.warn("注册失败: 用户名冲突 - {}", userDTO.username());
            return ResponseEntity.status(409).body(
                    ResponseDTO.error(409, "用户名已被占用")
            );
        }
    }

    // 实体类转响应DTO工具方法
    private UserResponse convertToUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getCreateTime()
        );
    }

    @GetMapping
    public ResponseEntity<PageResult<UserDTO>> getUsers(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size
    ) {
        Page<User> userPage = userService.getUsers(page, size);
        List<UserDTO> dtos = userPage.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(new PageResult<>(
                dtos,
                userPage.getTotal(),
                userPage.getSize(),
                userPage.getCurrent()
        ));
    }

    @PostMapping
    public ResponseEntity<UserDTO> createUser(@Valid @RequestBody UserCreateDTO dto) {
        User user = userService.createUser(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(user));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDTO> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateDTO dto
    ) {
        User user = userService.updateUser(id, dto);
        return ResponseEntity.ok(convertToDTO(user));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/enabled")
    public ResponseEntity<Void> updateEnabled(
            @PathVariable Long id,
            @RequestBody Map<String, Boolean> body
    ) {
        userService.updateEnabled(id, body.get("enabled") ? 1 : 0);
        return ResponseEntity.ok().build();
    }

    private UserDTO convertToDTO(User user) {
        return UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .gender(user.getGender())
                .email(user.getEmail())
                .phone(user.getPhone())
                .enabled(user.isEnabled())
                .createTime(user.getCreateTime())
                .build();
    }

    @Data
    @AllArgsConstructor
    static class PageResult<T> {
        private List<T> list;
        private Long total;
        private Long size;
        private Long current;
    }

    @PatchMapping("/{id}/password")
public ResponseEntity<Void> updatePassword(
        @PathVariable Long id,
        @RequestBody Map<String, String> passwordMap,
        @AuthenticationPrincipal CustomUserDetails userDetails) {

    String oldPassword = passwordMap.get("oldPassword");
    String newPassword = passwordMap.get("newPassword");

    userService.updatePassword(id, oldPassword, newPassword, userDetails);

    return ResponseEntity.ok().build();
}

@PostMapping("/{id}/avatar")
public ResponseEntity<Void> updateAvatar(
        @PathVariable Long id,
        @RequestParam("avatar") MultipartFile file,
        @AuthenticationPrincipal CustomUserDetails userDetails) {

    try {
        // 获取文件的 Base64 编码并添加前缀
        String base64Image = "data:image/png;base64," + Base64.getEncoder().encodeToString(file.getBytes());

        // 调用 Service 层更新用户头像
        userService.updateAvatar(id, base64Image, userDetails);

        return ResponseEntity.ok().build();
    } catch (IOException e) {
        log.error("头像上传失败", e);
        return ResponseEntity.status(500).build();
    }
}




}