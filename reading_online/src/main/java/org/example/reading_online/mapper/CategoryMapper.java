package org.example.reading_online.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.reading_online.model.pojo.Category;
import java.util.List;
import java.util.Optional;

@Mapper
public interface CategoryMapper extends BaseMapper<Category> {

    /**
     * 根据ID查询未删除的分类（替换原selectById方法）
     * @param id 分类ID
     * @return Optional包装的分类对象
     */
    default Optional<Category> findActiveById(Long id) {
        return Optional.ofNullable(selectOne(new LambdaQueryWrapper<Category>()
                .eq(Category::getId, id)
                .eq(Category::getIsDeleted, false)));
    }

    /**
     * 原生ID查询（保留需要时使用）
     */
    @Deprecated
    @Select("SELECT * FROM category WHERE id = #{id}")
    Category legacySelectById(@Param("id") Long id);//方法废弃

    // 修改其他方法使用统一字段名
    default Optional<Category> findByName(String name) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<Category>()
                .eq(Category::getName, name)
                .eq(Category::getIsDeleted, false);
        return Optional.ofNullable(selectOne(wrapper));
    }

    @Select("SELECT * FROM category WHERE id = #{id}")
    Category selectById(@Param("id") Long id);
    /**
     * 检查分类名称是否存在（排除指定ID）
     * @param name 待检查名称
     * @param excludeId 需要排除的ID（允许为null）
     * @return true表示存在名称冲突，false表示可用
     */
    default boolean existsByNameExcludingId(String name, Long excludeId) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<Category>()
                .eq(Category::getName, name)
                .ne(excludeId != null, Category::getId, excludeId)
                .eq(Category::getIsDeleted, false); // 字段名已改为 deleted
        return selectCount(wrapper) > 0;
    }

    /**
     * 获取所有有效分类（排除已删除）
     * @return 按创建时间倒序排列的分类列表
     */
    default List<Category> findActiveCategories() {
        return selectList(new LambdaQueryWrapper<Category>()
                .eq(Category::getIsDeleted, false) // 字段名已改为 deleted
                .orderByDesc(Category::getCreateTime));
    }

    /**
     * 分页查询有效分类
     * @param page 分页参数（包含页码、页大小）
     * @return 分页结果（按创建时间倒序排列）
     */
    default Page<Category> pageActiveCategories(Page<Category> page) {
        return selectPage(page, new LambdaQueryWrapper<Category>()
                .eq(Category::getIsDeleted, false) // 字段名已改为 deleted
                .orderByDesc(Category::getCreateTime));
    }
    /**
     * 获取有效的分类（带删除状态检查）
     * @param id 分类ID
     * @return 存在的未删除分类
     */
    default Optional<Category> findValidById(Long id) {
        return Optional.ofNullable(selectOne(new LambdaQueryWrapper<Category>()
                .eq(Category::getId, id)
                .eq(Category::getIsDeleted, 0))); // 假设实体类字段名为 isDeleted
    }
}