package org.example.reading_online.controller;

import org.example.reading_online.model.pojo.Category;
import org.example.reading_online.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;

    /**
     * 创建分类
     * @param name 分类名称（必须唯一）
     */
    @PostMapping
    public ResponseEntity<Category> createCategory(
            @RequestParam String name,
            @RequestParam(required = false) String description) {
        Category category = categoryService.createCategory(name, description);
        return ResponseEntity.status(HttpStatus.CREATED).body(category);
    }

    /**
     * 删除分类（软删除）
     * @param id 分类ID
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * 为分类添加标签（需要校验分类和标签存在性）
     */
    @PostMapping("/{categoryId}/tags/{tagId}")
    public ResponseEntity<Void> addTagToCategory(
            @PathVariable Long categoryId,
            @PathVariable Long tagId) {
        categoryService.addTagToCategory(categoryId, tagId);
        return ResponseEntity.noContent().build();
    }

    /**
     * 获取所有有效分类（自动过滤已删除）
     */
    @GetMapping
    public ResponseEntity<List<Category>> getAllCategories() {
        return ResponseEntity.ok(categoryService.getAllCategories());
    }
}