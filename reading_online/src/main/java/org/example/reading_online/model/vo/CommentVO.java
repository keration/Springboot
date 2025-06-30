package org.example.reading_online.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class CommentVO {
    private Long id;
    private UserInfo user;      // 用户信息嵌套对象
    private String content;
    private Double rating;
    private Integer likeCount;
    private Boolean liked;     // 当前用户是否点赞

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime createTime;

    private List<CommentVO> replies; // 子评论列表

    // 用户信息嵌套DTO
    @Data
    @Builder
    public static class UserInfo {
        private Long userId;
        private String nickname;
        private String avatar;
        private String levelBadge;
    }
}