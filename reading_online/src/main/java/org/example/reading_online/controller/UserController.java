package org.example.reading_online.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.reading_online.model.dto.PageResult;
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
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@Validated
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<ResponseDTO<UserResponse>> registerUser(
            @Valid @RequestBody UserRegisterDTO userDTO) {
        log.info("注册请求: username={}", userDTO.username());
        User newUser = userService.registerUser(userDTO);
        UserResponse response = convertToUserResponse(newUser);
        log.info("用户注册成功: username={}", newUser.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ResponseDTO.success("注册成功", response));
    }

    private UserResponse convertToUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getCreateTime()
        );
    }

    @GetMapping("/users")
    public ResponseEntity<PageResult<UserDTO>> getUsers(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size
    ) {
        Page<User> userPage = userService.getUsers(page, size);
        List<UserDTO> dtos = userPage.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(PageResult.fromMPPage(userPage, this::convertToDTO));
    }

    @PostMapping("/users")
    public ResponseEntity<UserDTO> createUser(@Valid @RequestBody UserCreateDTO dto) {
        User user = userService.createUser(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(user));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<UserDTO> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateDTO dto
    ) {
        User user = userService.updateUser(id, dto);
        return ResponseEntity.ok(convertToDTO(user));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/users/{id}/enabled")
    public ResponseEntity<Void> updateEnabled(
            @PathVariable Long id,
            @Valid @RequestBody UserEnabledUpdateRequest request
    ) {
        userService.updateEnabled(id, request.enabled() ? 1 : 0);
        return ResponseEntity.noContent().build();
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

    @PatchMapping("/users/{id}/password")
    public ResponseEntity<Void> updatePassword(
            @PathVariable Long id,
            @Valid @RequestBody PasswordUpdateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        userService.updatePassword(id, request.oldPassword(), request.newPassword(), userDetails);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/users/{id}/avatar")
    public ResponseEntity<Void> updateAvatar(
            @PathVariable Long id,
            @RequestParam("avatar") MultipartFile file,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        try {
            String base64Image = "data:image/png;base64," + Base64.getEncoder().encodeToString(file.getBytes());
            userService.updateAvatar(id, base64Image, userDetails);
            return ResponseEntity.noContent().build();
        } catch (IOException e) {
            log.error("头像上传失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    public record UserEnabledUpdateRequest(boolean enabled) {}

    public record PasswordUpdateRequest(
            @NotBlank String oldPassword,
            @NotBlank @Size(min = 6, max = 50) String newPassword
    ) {}
}
