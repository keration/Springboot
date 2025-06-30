package org.example.reading_online.security.service.impl;

import org.example.reading_online.mapper.UserMapper;
import org.example.reading_online.model.pojo.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.example.reading_online.security.config.CustomUserDetails;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Set;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    private final UserMapper userMapper;

    public UserDetailsServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

@Override
@Transactional(readOnly = true)
public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    User user = userMapper.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("用户不存在"));

    // 手动设置 role 枚举
    Integer roleCode = user.getRoleCode();
    User.Role role = User.Role.fromValue(roleCode); // 确保这个方法存在
    user.setRole(role);

    // 设置权限集合
    Set<User.Role> roles = Collections.singleton(role);
    user.setRoles(roles);

    return new CustomUserDetails(user);
}






}