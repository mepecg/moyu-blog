package com.moyu.blog.controller;

import com.moyu.blog.domain.ArticleStatus;
import com.moyu.blog.dto.AdminDtos.AdminArticleDto;
import com.moyu.blog.dto.AdminDtos.AdminCommentDto;
import com.moyu.blog.dto.AdminDtos.OverviewDto;
import com.moyu.blog.dto.AdminDtos.UserAdminDto;
import com.moyu.blog.dto.AdminDtos.UserUpdateRequest;
import com.moyu.blog.dto.ContentDtos.CategoryDto;
import com.moyu.blog.dto.ContentDtos.CategoryRequest;
import com.moyu.blog.dto.ContentDtos.TagDto;
import com.moyu.blog.dto.ContentDtos.TagRequest;
import com.moyu.blog.service.AdminService;
import com.moyu.blog.service.CategoryService;
import com.moyu.blog.service.CommentService;
import com.moyu.blog.service.CurrentUserService;
import com.moyu.blog.service.TagService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final CategoryService categoryService;
    private final TagService tagService;
    private final CommentService commentService;
    private final CurrentUserService currentUserService;

    public AdminController(AdminService adminService, CategoryService categoryService, TagService tagService,
                           CommentService commentService, CurrentUserService currentUserService) {
        this.adminService = adminService;
        this.categoryService = categoryService;
        this.tagService = tagService;
        this.commentService = commentService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/overview")
    public OverviewDto overview() {
        return adminService.overview();
    }

    @GetMapping("/users")
    public Page<UserAdminDto> users(@RequestParam(required = false) String keyword,
                                    @RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "10") int size) {
        return adminService.listUsers(keyword, page, size);
    }

    @PatchMapping("/users/{id}")
    public UserAdminDto updateUser(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest request) {
        return adminService.updateUser(id, request, currentUserService.requireUser());
    }

    @GetMapping("/articles")
    public Page<AdminArticleDto> articles(@RequestParam(required = false) String keyword,
                                          @RequestParam(required = false) ArticleStatus status,
                                          @RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "10") int size) {
        return adminService.listArticles(keyword, status, page, size);
    }

    @GetMapping("/comments")
    public Page<AdminCommentDto> comments(@RequestParam(required = false) String keyword,
                                          @RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "10") int size) {
        return adminService.listComments(keyword, page, size);
    }

    @DeleteMapping("/comments/{id}")
    public ResponseEntity<Void> deleteComment(@PathVariable Long id) {
        commentService.delete(id, currentUserService.requireUser());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/categories")
    public List<CategoryDto> categories() {
        return categoryService.listAdmin();
    }

    @PostMapping("/categories")
    public ResponseEntity<CategoryDto> createCategory(@Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.create(request));
    }

    @PutMapping("/categories/{id}")
    public CategoryDto updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        return categoryService.update(id, request);
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        categoryService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/tags")
    public List<TagDto> tags() {
        return tagService.listAdmin();
    }

    @PostMapping("/tags")
    public ResponseEntity<TagDto> createTag(@Valid @RequestBody TagRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tagService.create(request));
    }

    @PutMapping("/tags/{id}")
    public TagDto updateTag(@PathVariable Long id, @Valid @RequestBody TagRequest request) {
        return tagService.update(id, request);
    }

    @DeleteMapping("/tags/{id}")
    public ResponseEntity<Void> deleteTag(@PathVariable Long id) {
        tagService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
