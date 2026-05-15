package org.example.reading_online.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.example.reading_online.enums.ErrorCode;
import org.example.reading_online.exception.BusinessException;
import org.example.reading_online.mapper.TagMapper;
import org.example.reading_online.model.pojo.Tag;
import org.example.reading_online.service.TagService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TagServiceImpl implements TagService {
    private final TagMapper tagMapper;

    @Override
    @Transactional
    public Tag createTag(String name, String description) {
        tagMapper.findByName(name).ifPresent(t -> {
            throw new BusinessException(ErrorCode.TAG_CONFLICT, "标签名称已存在: " + name);
        });

        Tag tag = Tag.builder()
                .name(name)
                .description(description)
                .isDeleted(0)
                .build();

        tagMapper.insert(tag);
        return tag;
    }

    @Override
    public List<Tag> getTagsByIds(List<Long> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return Collections.emptyList();
        }
        return tagMapper.selectBatchIds(tagIds);
    }


    @Override
    @Transactional
    public void deleteTag(Long id) {
        Tag tag = tagMapper.selectById(id);
        if (tag == null || tag.getIsDeleted() == 1) {
            throw new BusinessException(ErrorCode.TAG_NOT_FOUND);
        }

        // 检查是否有分类关联
        if (hasCategoryAssociations(id)) {
            throw new BusinessException(ErrorCode.TAG_HAS_CATEGORIES);
        }

        tag.setIsDeleted(1);
        tagMapper.updateById(tag);
    }

    @Override
    @Transactional
    public Tag updateTag(Long id, String newName, String newDesc) {
        Tag tag = tagMapper.selectById(id);
        if (tag == null || tag.getIsDeleted() == 1) {
            throw new BusinessException(ErrorCode.TAG_NOT_FOUND);
        }

        if (!tag.getName().equals(newName)) {
            if (tagMapper.existsByNameExcludingId(newName, id)) {
                throw new BusinessException(ErrorCode.TAG_CONFLICT);
            }
            tag.setName(newName);
        }

        tag.setDescription(newDesc);
        tagMapper.updateById(tag);
        return tag;
    }

    @Override
    public List<Tag> getAllTags() {
        return tagMapper.selectList(new QueryWrapper<Tag>()
                .eq("is_deleted", 0)
                .orderByDesc("create_time"));
    }

    @Override
    public Tag getTagById(Long id) {
        return Optional.ofNullable(tagMapper.selectById(id))
                .filter(t -> t.getIsDeleted() == 0)
                .orElseThrow(() -> new BusinessException(ErrorCode.TAG_NOT_FOUND));
    }

    private boolean hasCategoryAssociations(Long tagId) {
        return tagMapper.countCategoryAssociations(tagId) > 0;
    }
}