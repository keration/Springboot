package org.example.reading_online.security.config;

import lombok.Data;
import org.example.reading_online.model.pojo.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

@Data
public class CustomUserDetails implements UserDetails {
    private final User user; // 核心：直接持有用户实体对象
    private final Collection<? extends GrantedAuthority> authorities;


    public CustomUserDetails(User user) {
    this.user = user;
    this.authorities = convertRoles(user.getRoles());

    // 调试日志
    if (user.getRoles() == null || user.getRoles().isEmpty()) {
        System.out.println("⚠️ 用户角色为空！");
    } else {
        System.out.println("✅ 角色数量：" + user.getRoles().size());
        user.getRoles().forEach(r -> System.out.println("Role: " + r.name()));
    }
}

    // 角色转权限逻辑（保持与用户实体解耦）
    private static Collection<? extends GrantedAuthority> convertRoles(Set<User.Role> roles) {
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.name()))
                .collect(Collectors.toList());
    }

    /*----------------- UserDetails接口实现（代理给User对象）-----------------*/
    @Override
    public String getUsername() {
        return user != null ? user.getUsername() : null; // 空安全防护
    }

    @Override
    public String getPassword() {
        return user != null ? user.getPassword() : null;
    }

    @Override
    public boolean isAccountNonExpired() {
        return user != null && user.isAccountNonExpired();
    }

    @Override
    public boolean isAccountNonLocked() {
        return user != null && user.isAccountNonLocked();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return user != null && user.isCredentialsNonExpired();
    }

    @Override
    public boolean isEnabled() {
        return user != null && user.isEnabled();
    }

    /*----------------- 扩展方法（按需添加）-----------------*/
    public String getEmail() {
        return user != null ? user.getEmail() : null;
    }

    public String getAvatarUrl() {
        return user != null ? user.getAvatarUrl() : null;
    }
}