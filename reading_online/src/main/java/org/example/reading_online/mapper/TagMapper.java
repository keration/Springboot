package org.example.reading_online.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;

import io.jsonwebtoken.lang.Collections;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.reading_online.model.pojo.Tag;

import java.util.List;
import java.util.Optional;

@Mapper
public interface TagMapper extends BaseMapper<Tag> {
    /**
     * 根据ID查询未删除的标签
     * @param id 标签ID
     * @return Optional包装的标签对象（自动过滤已删除）
     */
    default Optional<Tag> findById(Long id) {
        return Optional.ofNullable(selectOne(new LambdaQueryWrapper<Tag>()
                .eq(Tag::getId, id)
                .eq(Tag::getIsDeleted, 0)));
    }

    /**
     * 批量查询未删除的标签
     * @param ids 标签ID列表
     * @return 存在的未删除标签列表（自动过滤无效ID）
     */
    default List<Tag> selectValidTagsByIds(@Param("ids") List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return Collections.emptyList();
        }
        return selectList(new LambdaQueryWrapper<Tag>()
                .in(Tag::getId, ids)
                .eq(Tag::getIsDeleted, 0));
    }
    /**
     * 根据名称查询未删除的标签（使用Lambda表达式）
     * @param name 标签名称
     * @return Optional包装的Tag对象
     */
    default Optional<Tag> findByName(String name) {
        LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<Tag>()
                .eq(Tag::getName, name)
                .eq(Tag::getIsDeleted, 0);
        return Optional.ofNullable(selectOne(wrapper));
    }

    /**
     * 检查标签名称是否存在（排除指定ID）
     * @param name 标签名称
     * @param excludeId 需要排除的ID（用于更新操作）
     * @return 是否存在冲突
     */
    default boolean existsByNameExcludingId(String name, Long excludeId) {
        LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<Tag>()
                .eq(Tag::getName, name)
                .ne(excludeId != null, Tag::getId, excludeId)
                .eq(Tag::getIsDeleted, 0);
        return selectCount(wrapper) > 0;
    }

    default int countCategoryAssociations(Long tagId) {
        return 0;
    }
}