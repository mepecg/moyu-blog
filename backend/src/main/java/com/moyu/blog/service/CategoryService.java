package com.moyu.blog.service;

import com.moyu.blog.domain.ArticleStatus;
import com.moyu.blog.domain.Category;
import com.moyu.blog.dto.ContentDtos.CategoryDto;
import com.moyu.blog.dto.ContentDtos.CategoryRequest;
import com.moyu.blog.exception.ApiException;
import com.moyu.blog.repository.ArticleRepository;
import com.moyu.blog.repository.CategoryRepository;
import com.moyu.blog.util.SlugUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ArticleRepository articleRepository;

    public CategoryService(CategoryRepository categoryRepository, ArticleRepository articleRepository) {
        this.categoryRepository = categoryRepository;
        this.articleRepository = articleRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> listPublic() {
        return categoryRepository.findAllByOrderByNameAsc().stream()
                .map(c -> toDto(c, articleRepository.countByStatusAndCategoryId(ArticleStatus.PUBLISHED, c.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> listAdmin() {
        return categoryRepository.findAllByOrderByNameAsc().stream()
                .map(c -> toDto(c, articleRepository.countByCategoryId(c.getId())))
                .toList();
    }

    @Transactional
    public CategoryDto create(CategoryRequest request) {
        String name = request.name().trim();
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new ApiException(HttpStatus.CONFLICT, "该分类名称已存在");
        }
        Category category = new Category();
        category.setName(name);
        String requestedSlug = request.slug() == null ? "" : SlugUtils.slugify(request.slug());
        String base = requestedSlug.isBlank() ? SlugUtils.slugify(name) : requestedSlug;
        category.setSlug(SlugUtils.uniqueSlug(base, categoryRepository::existsBySlug));
        category.setDescription(trimToNull(request.description()));
        String color = trimToNull(request.color());
        category.setColor(color == null ? "#6b7a90" : color);
        categoryRepository.saveAndFlush(category);
        return toDto(category, 0);
    }

    @Transactional
    public CategoryDto update(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "分类不存在"));
        String name = request.name().trim();
        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new ApiException(HttpStatus.CONFLICT, "该分类名称已存在");
        }
        category.setName(name);
        if (request.slug() != null && !request.slug().isBlank()) {
            String slug = SlugUtils.slugify(request.slug());
            if (slug.isBlank()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "分类标识格式不正确");
            }
            if (categoryRepository.existsBySlugAndIdNot(slug, id)) {
                throw new ApiException(HttpStatus.CONFLICT, "该分类标识已被使用");
            }
            category.setSlug(slug);
        }
        category.setDescription(trimToNull(request.description()));
        String color = trimToNull(request.color());
        category.setColor(color == null ? "#6b7a90" : color);
        categoryRepository.saveAndFlush(category);
        return toDto(category, articleRepository.countByCategoryId(id));
    }

    @Transactional
    public void delete(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "分类不存在"));
        if (articleRepository.countByCategoryId(id) > 0) {
            throw new ApiException(HttpStatus.CONFLICT, "该分类下仍有文章，请先调整文章分类");
        }
        categoryRepository.delete(category);
    }

    private CategoryDto toDto(Category category, long count) {
        return new CategoryDto(category.getId(), category.getName(), category.getSlug(),
                category.getDescription(), category.getColor(), count);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
