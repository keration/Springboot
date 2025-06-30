package org.example.reading_online.model.pojo;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import lombok.Getter;
import lombok.experimental.Accessors;


@Data
@Builder
@Accessors(chain = true) // 支持链式调用
@TableName(value = "category", autoResultMap = true) // 启用自动结果映射
public class Category {
    // ================== 核心字段 ==================
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField(value = "name", updateStrategy = FieldStrategy.NOT_EMPTY)
    private String name;

    @TableField("description")
    private String description;

    // ================== 系统字段 ==================
    @Getter
    @TableLogic(value = "0", delval = "1") // 逻辑删除配置
    @TableField("is_deleted") // 映射数据库字段名
    private Boolean isDeleted; // 使用包装类型

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    // ================== 关联字段 ==================
    @TableField(exist = false)
    @Builder.Default // 确保 Builder 模式初始化
    private List<Tag> tags = new ArrayList<>();

    // ================== 领域方法 ==================

    /**
     * 检查分类是否有效（未删除）
     */
    public boolean isValid() {
        return !Boolean.TRUE.equals(isDeleted);
    }

    /**
     * 添加标签（自动去重）
     * @return true表示实际添加了新标签
     */
    public boolean addTag(Tag tag) {
        if (tag == null || tag.getId() == null) return false;
        boolean exists = tags.stream()
                .anyMatch(t -> Objects.equals(t.getId(), tag.getId()));
        if (!exists) {
            return tags.add(tag);
        }
        return false;
    }
    /**
     * 检查是否包含指定标签
     * @param tagId 标签ID
     * @return 存在返回 true，否则 false
     */
    public boolean containsTag(Long tagId) {
        if (tagId == null || tags.isEmpty()) return false;
        return tags.stream()
                .anyMatch(tag -> tagId.equals(tag.getId()));
    }


    /**
     * 批量添加标签
     * @return 实际新增的标签数量
     */
    public int addTags(List<Tag> newTags) {
        int count = 0;
        for (Tag tag : newTags) {
            if (addTag(tag)) count++;
        }
        return count;
    }

    /**
     * 移除指定标签
     * @return true表示实际移除了标签
     */
    public boolean removeTag(Long tagId) {
        return tags.removeIf(tag -> Objects.equals(tag.getId(), tagId));
    }
}