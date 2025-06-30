package org.example.reading_online.security.model;

import lombok.Getter;
import org.example.reading_online.model.pojo.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;
import java.util.stream.Collectors;

@Getter
public class UserDetailsImpl implements UserDetails {
    private final User user;
    private final Collection<? extends GrantedAuthority> authorities;

    public UserDetailsImpl(User user) {
        this.user = user;
        // 动态获取用户权限（支持多角色）
        this.authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.name()))
                .collect(Collectors.toList());
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return this.authorities;
    }

    @Override
    public String getPassword() {
        return user.getPassword(); // 确保密码已加密存储
    }

    @Override
    public String getUsername() {
        return user.getUsername();
    }

    // 映射数据库字段实现状态控制
    @Override
    public boolean isAccountNonExpired() {
        return user.isAccountNonExpired(); // 新增数据库布尔字段
    }

    @Override
    public boolean isAccountNonLocked() {
        return user.isAccountNonLocked(); // 新增数据库布尔字段
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // 根据需求调整
    }

    @Override
    public boolean isEnabled() {
        return user.isEnabled(); // 新增数据库布尔字段
    }
}