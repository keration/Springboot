package org.example.reading_online.security.config;

import lombok.extern.slf4j.Slf4j;
import org.example.reading_online.model.pojo.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class CustomUserDetails implements UserDetails {
    private final User user;
    private final Collection<? extends GrantedAuthority> authorities;

    public CustomUserDetails(User user) {
        this.user = user;
        this.authorities = convertRoles(user.getRoles());

        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            log.warn("用户角色为空，username={}", user.getUsername());
        } else {
            log.debug("用户角色数量：{}，username={}", user.getRoles().size(), user.getUsername());
        }
    }

    private static Collection<? extends GrantedAuthority> convertRoles(Set<User.Role> roles) {
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.name()))
                .collect(Collectors.toList());
    }

    public User getUser() {
        return user;
    }

    @Override
    public String getUsername() {
        return user != null ? user.getUsername() : null;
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

    public String getEmail() {
        return user != null ? user.getEmail() : null;
    }

    public String getAvatarUrl() {
        return user != null ? user.getAvatarUrl() : null;
    }
}
