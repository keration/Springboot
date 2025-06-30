package org.example.reading_online.model.dto.category;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.Range;
@Data
public class CategoryQueryDTO {
    @NotNull(message = "分类ID不能为空")
    private Long categoryId;

    @Min(value = 1, message = "页码最小为1")
    private Integer page = 1;

    @Range(min = 1, max = 100, message = "每页数量1-100")
    private Integer size = 10;
}