package pl.edu.shop.catalog.category.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.shop.catalog.category.domain.Category;
import pl.edu.shop.catalog.category.dto.CategoryResponse;
import pl.edu.shop.catalog.category.dto.CreateCategoryRequest;
import pl.edu.shop.catalog.category.dto.UpdateCategoryRequest;
import pl.edu.shop.catalog.category.repository.CategoryRepository;
import pl.edu.shop.common.util.SlugUtil;
import pl.edu.shop.exception.ConflictException;
import pl.edu.shop.exception.NotFoundException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    public List<CategoryResponse> list() {
        return categoryRepository.findAll().stream().map(c -> new CategoryResponse(c.getId(), c.getName(), c.getSlug())).toList();
    }

    public CategoryResponse create(CreateCategoryRequest req) {
        String slug = SlugUtil.toSlug(req.getName());
        if (categoryRepository.existsBySlug(slug)) throw new ConflictException("Category slug already exists");
        Category category = new Category();
        category.setName(req.getName());
        category.setSlug(slug);
        categoryRepository.save(category);
        return new CategoryResponse(category.getId(), category.getName(), category.getSlug());
    }

    public CategoryResponse update(Long id, UpdateCategoryRequest req) {
        Category category = categoryRepository.findById(id).orElseThrow(() -> new NotFoundException("Category not found"));
        String slug = SlugUtil.toSlug(req.getName());
        if (!category.getSlug().equals(slug) && categoryRepository.existsBySlug(slug)) throw new ConflictException("Category slug already exists");
        category.setName(req.getName());
        category.setSlug(slug);
        categoryRepository.save(category);
        return new CategoryResponse(category.getId(), category.getName(), category.getSlug());
    }

    public void delete(Long id) {
        if (!categoryRepository.existsById(id)) throw new NotFoundException("Category not found");
        categoryRepository.deleteById(id);
    }

    public Category getEntity(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Category not found"));
    }
}
