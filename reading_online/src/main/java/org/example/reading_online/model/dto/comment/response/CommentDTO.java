package org.example.reading_online.model.dto.comment.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentDTO {
    private String content;          // 评论内容
    private String nickname;         // 用户昵称（来自User表）
    private String avatarUrl;        // 用户头像URL（来自User表）
    private LocalDateTime createTime; // 评论创建时间
    private Long chapterId;          // 所属章节ID
    private Long userId;
    private Long Id;
}
