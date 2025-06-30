package org.example.reading_online.service;
import org.example.reading_online.model.pojo.Category;
import java.util.List;

public interface CategoryService {
    Category createCategory(String name, String description);
    void deleteCategory(Long id);
    Category updateCategory(Long id, String newName, String newDesc);
    List<Category> getAllCategories();
    Category getById(Long id);
    void addTagToCategory(Long categoryId, Long tagId);
    void removeTagFromCategory(Long categoryId, Long tagId);
}