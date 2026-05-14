package org.example.reading_online.service.impl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;

import org.example.reading_online.enums.ErrorCode;
import org.example.reading_online.model.dto.user.request.UserCreateDTO;
import org.example.reading_online.model.dto.user.request.UserRegisterDTO;
import org.example.reading_online.exception.BusinessException;
import org.example.reading_online.mapper.UserMapper;
import org.example.reading_online.model.dto.user.request.UserUpdateDTO;
import org.example.reading_online.model.pojo.User;
import org.example.reading_online.model.vo.CommentVO;
import org.example.reading_online.security.config.CustomUserDetails;
import org.example.reading_online.service.UserService;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public User registerUser(UserRegisterDTO userDTO) {
        if (checkUsernameExists(userDTO.username())) {
            throw new BusinessException(ErrorCode.USERNAME_CONFLICT);
        }

        if (checkEmailExists(userDTO.email())) {
            throw new BusinessException(ErrorCode.EMAIL_CONFLICT);
        }

        User user = User.builder()
                .username(userDTO.username())
                .nickname(userDTO.nickname())
                .password(passwordEncoder.encode(userDTO.password()))
                .email(userDTO.email())
                .createTime(LocalDateTime.now())
                .enabled(true)
                .accountNonExpired(true)
                .accountNonLocked(true)
                .credentialsNonExpired(true)
                .build();

        userMapper.insert(user);
        return user;
    }

    private boolean checkUsernameExists(String username) {
        return userMapper.selectCount(
                new QueryWrapper<User>().eq("username", username)
        ) > 0;
    }

    private boolean checkEmailExists(String email) {
        return userMapper.selectCount(
                new QueryWrapper<User>().eq("email", email)
        ) > 0;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        return userMapper.findByUsername(username)
                .map(user -> new org.springframework.security.core.userdetails.User(
                        user.getUsername(),
                        user.getPassword(),
                        Collections.emptyList()))
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在"));
    }

    @Override
    public CommentVO.UserInfo getUserInfo(Long userId) {
        return userMapper.selectUserInfo(userId);
    }

    @Override
    public User getById(Long userId) {
        return userMapper.selectById(userId);
    }

    @Override
    @Transactional
    public void updateUserRole(Long userId, String role) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        try {
            User.Role roleEnum = User.Role.valueOf(role.toUpperCase());
            user.setRole(roleEnum);
            userMapper.updateById(user);
        } catch (IllegalArgumentException e) {
            throw new BusinessException(ErrorCode.INVALID_ROLE);
        }
    }

    @Override
    public Page<User> getUsers(Integer page, Integer size) {
        Page<User> pageParam = new Page<>(page, size);
        return this.lambdaQuery()
                .orderByDesc(User::getCreateTime)
                .page(pageParam);
    }

    @Override
    @Transactional
    public User createUser(UserCreateDTO dto) {
        if (lambdaQuery().eq(User::getUsername, dto.getUsername()).exists()) {
            throw new BusinessException(ErrorCode.USERNAME_CONFLICT);
        }

        User user = User.builder()
                .username(dto.getUsername())
                .password(passwordEncoder.encode(dto.getPassword()))
                .nickname(dto.getNickname())
                .gender(dto.getGender())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .enabled(true)
                .accountNonExpired(true)
                .accountNonLocked(true)
                .credentialsNonExpired(true)
                .build();

        save(user);
        return user;
    }

    @Override
    @Transactional
    public User updateUser(Long id, UserUpdateDTO dto) {
        User user = getById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        user.setNickname(dto.getNickname());
        user.setGender(dto.getGender());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());

        updateById(user);
        return user;
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        if (!removeById(id)) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
    }

    @Override
    @Transactional
    public void updateEnabled(Long id, Integer enabled) {
        if (!lambdaUpdate()
                .eq(User::getId, id)
                .set(User::isEnabled, enabled)
                .update()) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
    }

    @Override
    @Transactional
    public void updatePassword(Long id, String oldPassword, String newPassword, CustomUserDetails userDetails) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        if (!user.getId().equals(userDetails.getUser().getId())) {
            throw new AccessDeniedException("无权修改他人密码");
        }

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BadCredentialsException("旧密码错误");
        }

        String encodedNewPassword = passwordEncoder.encode(newPassword);
        user.setPassword(encodedNewPassword);
        userMapper.updateById(user);
    }

    @Override
    @Transactional
    public void updateAvatar(Long id, String base64Image, CustomUserDetails userDetails) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        if (!user.getId().equals(userDetails.getUser().getId())) {
            throw new AccessDeniedException("无权修改此用户头像");
        }

        user.setAvatarUrl(base64Image);
        userMapper.updateById(user);
    }
}
