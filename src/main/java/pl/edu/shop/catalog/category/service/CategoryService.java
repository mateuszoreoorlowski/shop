package pl.edu.shop.catalog.category.service;

import pl.edu.shop.catalog.category.domain.Category;
import pl.edu.shop.catalog.category.dto.CategoryResponse;
import pl.edu.shop.catalog.category.dto.CreateCategoryRequest;
import pl.edu.shop.catalog.category.dto.UpdateCategoryRequest;

import java.util.List;

public interface CategoryService {
    List<CategoryResponse> list();
    CategoryResponse create(CreateCategoryRequest req);
    CategoryResponse update(Long id, UpdateCategoryRequest req);
    void delete(Long id);
    Category getEntity(Long id);
}
