package org.example.reading_online.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.reading_online.model.dto.ResponseDTO;
import org.example.reading_online.model.dto.login.request.LoginRequest;
import org.example.reading_online.model.dto.login.response.LoginResponse;
import org.example.reading_online.model.pojo.User;
import org.example.reading_online.security.config.CustomUserDetails;
import org.example.reading_online.utils.JwtUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    public AuthController(AuthenticationManager authenticationManager, JwtUtils jwtUtils) {
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
    }

    @PostMapping("/login")
    public ResponseEntity<ResponseDTO<LoginResponse>> login(
            @Validated @RequestBody LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password())
            );
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            User user = userDetails.getUser();

            List<String> roles = userDetails.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toList());

            long expiresAt = System.currentTimeMillis() + jwtUtils.getExpiration();

            return ResponseEntity.ok(ResponseDTO.success(
                    "登录成功",
                    new LoginResponse(
                            new LoginResponse.LoginData(
                                    jwtUtils.generateToken(user.getUsername(), roles),
                                    user.getUsername(),
                                    user.getAvatarUrl(),
                                    user.getId(),
                                    roles,
                                    expiresAt
                            ),
                            LocalDateTime.now()
                    )
            ));
        } catch (AuthenticationException e) {
            String message = e instanceof BadCredentialsException
                    ? "用户名或密码错误" : "登录失败";
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ResponseDTO.error(HttpStatus.UNAUTHORIZED.value(), message));
        }
    }
}
