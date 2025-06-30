package org.example.reading_online.service.impl;

import org.example.reading_online.enums.ErrorCode;
import org.example.reading_online.exception.BusinessException;
import org.example.reading_online.mapper.CategoryMapper;
import org.example.reading_online.mapper.TagMapper;
import org.example.reading_online.model.pojo.Category;
import org.example.reading_online.model.pojo.Tag;
import org.example.reading_online.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;

    // 分类允许关联的最大标签数量
    private static final int MAX_TAGS_PER_CATEGORY = 50;

    /**
     * 创建新分类
     * @param name 分类名称（必须唯一）
     * @param description 分类描述（可选）
     * @return 创建成功的分类实体
     * @throws BusinessException 当名称冲突时抛出 CATEGORY_CONFLICT 异常
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Category createCategory(String name, String description) {
        validateCategoryName(name);

        // 检查名称唯一性
        checkNameConflict(name, null);

        Category category = Category.builder()
                .name(name.trim())
                .description(description != null ? description.trim() : "")
                .isDeleted(false)
                .build();

        categoryMapper.insert(category);
        log.info("创建分类成功 | ID:{} | 名称:{}", category.getId(), name);
        return category;
    }


    @Override
    public Category getById(Long id) {
        return categoryMapper.findActiveById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_NOT_FOUND));
    }

    /**
     * 软删除分类
     * @param id 分类ID
     * @throws BusinessException 当分类不存在、已删除或存在关联标签时抛出对应异常
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCategory(Long id) {
        Category category = getExistingCategory(id);

        // 检查标签关联
        if (!category.getTags().isEmpty()) {
            String msg = String.format("分类[%s]存在 %d 个关联标签，禁止删除",
                    category.getName(), category.getTags().size());
            log.warn(msg);
            throw new BusinessException(ErrorCode.CATEGORY_HAS_TAGS, msg);
        }

        // 执行软删除
        category.setIsDeleted(true);
        categoryMapper.updateById(category);
        log.info("删除分类成功 | ID:{}", id);
    }

    /**
     * 更新分类信息
     * @param id 分类ID
     * @param newName 新名称（可选，为空时不更新）
     * @param newDesc 新描述（可选，为空时不更新）
     * @return 更新后的分类实体
     * @throws BusinessException 当分类不存在或名称冲突时抛出对应异常
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Category updateCategory(Long id, String newName, String newDesc) {
        Category category = getExistingCategory(id);

        // 名称变更校验
        if (StringUtils.hasText(newName) && !newName.equals(category.getName())) {
            validateCategoryName(newName);
            checkNameConflict(newName, id);
            category.setName(newName.trim());
        }

        // 更新描述
        if (newDesc != null) {
            category.setDescription(newDesc.trim());
        }

        categoryMapper.updateById(category);
        log.info("更新分类成功 | ID:{}", id);
        return category;
    }

    /**
     * 获取所有有效分类（排除已删除）
     * @return 分类列表（按创建时间倒序排列）
     */
    @Override
    public List<Category> getAllCategories() {
        return categoryMapper.findActiveCategories();
    }

    /**
     * 为分类添加标签关联
     * @param categoryId 分类ID
     * @param tagId 标签ID
     * @throws BusinessException 当分类/标签不存在、达到标签上限或已关联时抛出对应异常
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addTagToCategory(Long categoryId, Long tagId) {
        Category category = getExistingCategory(categoryId);
        Tag tag = getExistingTag(tagId);

        // 检查标签数量限制
        if (category.getTags().size() >= MAX_TAGS_PER_CATEGORY) {
            String msg = String.format("分类最多允许添加 %d 个标签", MAX_TAGS_PER_CATEGORY);
            log.warn(msg);
            throw new BusinessException(ErrorCode.CATEGORY_TAG_LIMIT, msg);
        }

        // 检查是否已关联
        if (category.containsTag(tagId)) {
            String msg = String.format("标签[%s]已关联该分类", tag.getName());
            log.warn(msg);
            throw new BusinessException(ErrorCode.TAG_ALREADY_LINKED, msg);
        }

        // 添加关联
        category.addTag(tag);
        categoryMapper.updateById(category);
        log.info("添加分类-标签关联 | 分类ID:{} | 标签ID:{}", categoryId, tagId);
    }

    /**
     * 移除分类的标签关联
     * @param categoryId 分类ID
     * @param tagId 标签ID
     * @throws BusinessException 当分类不存在或未关联该标签时抛出对应异常
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeTagFromCategory(Long categoryId, Long tagId) {
        Category category = getExistingCategory(categoryId);

        if (!category.removeTag(tagId)) {
            String msg = String.format("标签ID:%d 未关联分类ID:%d", tagId, categoryId);
            log.warn(msg);
            throw new BusinessException(ErrorCode.TAG_NOT_LINKED, msg);
        }

        categoryMapper.updateById(category);
        log.info("移除分类-标签关联 | 分类ID:{} | 标签ID:{}", categoryId, tagId);
    }

    // region 私有工具方法

    /**
     * 获取存在的有效分类（未删除）
     * @param categoryId 分类ID
     * @return 分类实体
     * @throws BusinessException 当分类不存在或已删除时抛出 CATEGORY_NOT_FOUND
     */
    private Category getExistingCategory(Long categoryId) {
        return categoryMapper.findValidById(categoryId)
                .orElseThrow(() -> {
                    log.warn("操作不存在的分类 | ID:{}", categoryId);
                    return new BusinessException(ErrorCode.CATEGORY_NOT_FOUND);
                });
    }

    /**
     * 获取存在的有效标签（未删除）
     * @param tagId 标签ID
     * @return 标签实体
     * @throws BusinessException 当标签不存在时抛出 TAG_NOT_FOUND
     */
    private Tag getExistingTag(Long tagId) {
        return Optional.ofNullable(tagMapper.selectById(tagId))
                .filter(t -> t.getIsDeleted() == 0) // 使用 Integer 类型判断
                .orElseThrow(() -> {
                    log.warn("操作不存在的标签 | ID:{}", tagId);
                    return new BusinessException(ErrorCode.TAG_NOT_FOUND);
                });
    }

    /**
     * 校验分类名称有效性
     * @param name 分类名称
     * @throws BusinessException 当名称为空或格式无效时抛出 INVALID_PARAMETER
     */
    private void validateCategoryName(String name) {
        if (!StringUtils.hasText(name)) {
            throw new BusinessException(ErrorCode.INVALID_PARAMETER, "分类名称不能为空");
        }
        if (name.length() > 50) {
            throw new BusinessException(ErrorCode.INVALID_PARAMETER, "分类名称最长50字符");
        }
    }

    /**
     * 检查名称冲突（排除指定ID）
     * @param name 待检查名称
     * @param excludeId 需要排除的ID（允许为null）
     * @throws BusinessException 当存在名称冲突时抛出 CATEGORY_CONFLICT
     */
    private void checkNameConflict(String name, Long excludeId) {
        if (categoryMapper.existsByNameExcludingId(name, excludeId)) {
            String msg = String.format("分类名称冲突: %s", name);
            log.warn(msg);
            throw new BusinessException(ErrorCode.CATEGORY_CONFLICT, msg);
        }
    }
    // endregion
}