package org.example.reading_online.model.pojo;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import java.time.LocalDateTime;
import java.util.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName("user")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class User {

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

    @TableField("account_non_locked")
    private boolean accountNonLocked;

    @TableField("account_non_expired")
    private boolean accountNonExpired;

    @TableField("credentials_non_expired")
    private boolean credentialsNonExpired;

    @JsonIgnore
    private String password;

    @TableField("avatar_url")
    private String avatarUrl;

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

    @TableField("role")
    private Integer roleCode;

    @TableField(exist = false)
    private Role role;

    @TableField(exist = false)
    private Set<Role> roles = new HashSet<>();

    @Getter
    public enum Role implements IEnum<Integer> {
        USER(0),
        ADMIN(1);

        private final int value;

        Role(int value) { this.value = value; }

        public static Role fromValue(int value) {
            return Arrays.stream(values())
                     .filter(r -> r.getValue() == value)
                     .findFirst()
                     .orElse(USER);
        }

        @Override
        public Integer getValue() { return this.value; }

        public String getAuthority() { return "ROLE_" + this.name(); }
    }
}
