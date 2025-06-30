package org.example.reading_online.model.dto.user.request;

import lombok.Builder;
import lombok.Data;
import org.example.reading_online.model.pojo.User;

import java.time.LocalDateTime;

@Data
@Builder
public class UserDTO {
    private Long id;
    private String username;
    private String nickname;
    private User.Gender gender;
    private String email;
    private String phone;
    private boolean enabled;
    private LocalDateTime createTime;
}