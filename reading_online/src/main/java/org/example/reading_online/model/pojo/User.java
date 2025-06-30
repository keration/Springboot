package org.example.reading_online.model.pojo;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.Range;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName("user")
@Slf4j
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class User implements UserDetails {

    @TableId(type = IdType.AUTO)
    private Long id;
    @EqualsAndHashCode.Include
    @TableField("username")
    private String username;

    @TableField("nickname")
    private String nickname;

    @TableField(updateStrategy = FieldStrategy.NOT_EMPTY)
    private String email;

    @TableField("phone")
    private String phone;

    @TableField("enabled")
    private boolean enabled;
    // 新增字段
    @TableField("gender")
    private Gender gender;
    public enum Gender implements IEnum<String> {
        MALE("MALE"),
        FEMALE("FEMALE");

        @EnumValue
        private final String dbValue;

        Gender(String dbValue) { this.dbValue = dbValue; }

        @Override
        public String getValue() { return this.dbValue; }
    }
    // User.java
    @TableField("account_non_locked")
    private boolean accountNonLocked;

    @TableField("account_non_expired")
    private boolean accountNonExpired;

    @TableField("credentials_non_expired")
    private boolean credentialsNonExpired;

    @JsonIgnore
    private String password;

    @TableField("avatar_url")
    private  String avatarUrl;

    private String signature;

    @Builder.Default
    private Integer score = 0;

    @TableField("social_uid")
    private String socialUid;

    @TableField("social_type")
    private String socialType;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    // 显式重写 UserDetails 接口方法（避免 Lombok 生成错误实现）
    @Override
    public boolean isAccountNonLocked() {
        return this.accountNonLocked;
    }

    @Override
    public boolean isEnabled() {
        return this.enabled;
    }

    // ==== 角色字段优化 ====
    @TableField("role ")
    private Integer roleCode; // 存储枚举的 code 到数据库

    @TableField(exist = false)
    private Role role; // 业务层使用的枚举对象

    @TableField(exist = false)
    private Set<Role> roles = new HashSet<>(); // 多角色支持（按需使用）



    // ==== 枚举定义优化 ====
    @Getter
public enum Role implements IEnum<Integer> {
    USER(0),
    ADMIN(1);

    private final int value;

    Role(int value) { this.value = value; }

    public static Role fromValue(int value) {
        return Arrays.stream(values())
                     .filter(role -> role.getValue() == value)
                     .findFirst()
                     .orElse(USER);
    }

    @Override
    public Integer getValue() { return this.value; }

    public String getAuthority() { return "ROLE_" + this.name(); }
}


@Override
public Collection<? extends GrantedAuthority> getAuthorities() {
    if (this.roles == null || this.roles.isEmpty()) {
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"));
    }
    return this.roles.stream()
                     .map(role -> new SimpleGrantedAuthority(role.getAuthority()))
                     .collect(Collectors.toList());
}




}

