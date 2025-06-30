package org.example.reading_online.model.dto.comment.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CommentCreateDTO {
    @NotNull(message = "小说ID不能为空")
    private Long novelId;

    private Long parentId; // 可为null表示顶级评论

    @NotBlank(message = "评论内容不能为空")
    @Size(min = 10, max = 500, message = "评论内容长度需在10-500字符之间")
    private String content;

    @DecimalMin(value = "0.5", message = "评分最低为0.5星")
    @DecimalMax(value = "5.0", message = "评分最高为5星")
    private Double rating;
}