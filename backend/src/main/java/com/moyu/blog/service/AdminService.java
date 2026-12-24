package com.moyu.blog.service;

import com.moyu.blog.domain.Article;
import com.moyu.blog.domain.ArticleStatus;
import com.moyu.blog.domain.Category;
import com.moyu.blog.domain.Role;
import com.moyu.blog.domain.User;
import com.moyu.blog.dto.AdminDtos.AdminArticleDto;
import com.moyu.blog.dto.AdminDtos.AdminCommentDto;
import com.moyu.blog.dto.AdminDtos.OverviewDto;
import com.moyu.blog.dto.AdminDtos.UserAdminDto;
import com.moyu.blog.dto.AdminDtos.UserUpdateRequest;
import com.moyu.blog.exception.ApiException;
import com.moyu.blog.repository.ArticleRepository;
import com.moyu.blog.repository.CategoryRepository;
import com.moyu.blog.repository.CommentRepository;
import com.moyu.blog.repository.TagRepository;
import com.moyu.blog.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final ArticleRepository articleRepository;
    private final CommentRepository commentRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final ArticleService articleService;
    private final CommentService commentService;

    public AdminService(UserRepository userRepository, ArticleRepository articleRepository,
                        CommentRepository commentRepository, CategoryRepository categoryRepository,
                        TagRepository tagRepository, ArticleService articleService, CommentService commentService) {
        this.userRepository = userRepository;
        this.articleRepository = articleRepository;
        this.commentRepository = commentRepository;
        this.categoryRepository = categoryRepository;
        this.tagRepository = tagRepository;
        this.articleService = articleService;
        this.commentService = commentService;
    }

    @Transactional(readOnly = true)
    public OverviewDto overview() {
        long articles = articleRepository.count();
        long published = articleRepository.countByStatus(ArticleStatus.PUBLISHED);
        return new OverviewDto(userRepository.count(), articles, published, articles - published,
                categoryRepository.count(), tagRepository.count(), commentRepository.count(),
                articleRepository.sumViewCount(),
                articleRepository.findTop6ByOrderByCreatedAtDesc().stream().map(this::toArticleDto).toList(),
                commentRepository.findTop6ByOrderByCreatedAtDesc().stream().map(commentService::toAdminDto).toList());
    }

    @Transactional(readOnly = true)
    public Page<UserAdminDto> listUsers(String keyword, int page, int size) {
        String trimmed = keyword == null ? null : keyword.trim();
        if (trimmed != null && trimmed.isEmpty()) {
            trimmed = null;
        }
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        return userRepository.search(trimmed, pageable).map(this::toUserAdminDto);
    }

    @Transactional
    public UserAdminDto updateUser(Long id, UserUpdateRequest request, User operator) {
        User target = userRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "用户不存在"));
        if (target.getId().equals(operator.getId())) {
            if (Boolean.FALSE.equals(request.enabled())) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "不能停用当前登录的管理员账号");
            }
            if (request.role() != null && request.role() != Role.ADMIN) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "不能取消当前登录管理员的管理权限");
            }
        }
        if (request.enabled() != null) {
            target.setEnabled(request.enabled());
        }
        if (request.role() != null) {
            target.setRole(request.role());
        }
        userRepository.saveAndFlush(target);
        return toUserAdminDto(target);
    }

    @Transactional(readOnly = true)
    public Page<AdminArticleDto> listArticles(String keyword, ArticleStatus status, int page, int size) {
        return articleService.adminList(keyword, status, page, size).map(this::toArticleDto);
    }

    @Transactional(readOnly = true)
    public Page<AdminCommentDto> listComments(String keyword, int page, int size) {
        return commentService.searchAdmin(keyword, page, size);
    }

    private UserAdminDto toUserAdminDto(User user) {
        return new UserAdminDto(user.getId(), user.getUsername(), user.getEmail(), user.getDisplayName(),
                user.getRole(), user.isEnabled(), user.getCreatedAt(),
                articleRepository.countByAuthorId(user.getId()), commentRepository.countByUserId(user.getId()));
    }

    private AdminArticleDto toArticleDto(Article article) {
        Category category = article.getCategory();
        return new AdminArticleDto(article.getId(), article.getTitle(), article.getSlug(), article.getStatus(),
                article.isFeatured(), article.getViewCount(), commentRepository.countByArticleId(article.getId()),
                article.getAuthor().getDisplayName(),
                category == null ? null : category.getName(), article.getCreatedAt(), article.getUpdatedAt());
    }
}
