package com.moyu.blog.controller;

import com.moyu.blog.dto.ContentDtos.CategoryDto;
import com.moyu.blog.dto.ContentDtos.SearchResponse;
import com.moyu.blog.dto.ContentDtos.TagDto;
import com.moyu.blog.service.CategoryService;
import com.moyu.blog.service.SearchService;
import com.moyu.blog.service.TagService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ContentController {

    private final CategoryService categoryService;
    private final TagService tagService;
    private final SearchService searchService;

    public ContentController(CategoryService categoryService, TagService tagService, SearchService searchService) {
        this.categoryService = categoryService;
        this.tagService = tagService;
        this.searchService = searchService;
    }

    @GetMapping("/categories")
    public List<CategoryDto> categories() {
        return categoryService.listPublic();
    }

    @GetMapping("/tags")
    public List<TagDto> tags() {
        return tagService.listPublic();
    }

    @GetMapping("/search")
    public SearchResponse search(@RequestParam(required = false, defaultValue = "") String q,
                                 @RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "5") int size) {
        return searchService.search(q, page, size);
    }
}
