package com.moyu.blog.service;

import com.moyu.blog.domain.Article;
import com.moyu.blog.domain.ArticleStatus;
import com.moyu.blog.domain.Category;
import com.moyu.blog.domain.Role;
import com.moyu.blog.domain.Tag;
import com.moyu.blog.domain.User;
import com.moyu.blog.dto.ArticleDtos.ArticleCard;
import com.moyu.blog.dto.ArticleDtos.ArticleDetail;
import com.moyu.blog.dto.ArticleDtos.ArticleRequest;
import com.moyu.blog.dto.ArticleDtos.TagDto;
import com.moyu.blog.exception.ApiException;
import com.moyu.blog.repository.ArticleRepository;
import com.moyu.blog.repository.CategoryRepository;
import com.moyu.blog.repository.CommentRepository;
import com.moyu.blog.repository.TagRepository;
import com.moyu.blog.util.SlugUtils;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final CommentRepository commentRepository;

    public ArticleService(ArticleRepository articleRepository, CategoryRepository categoryRepository,
                          TagRepository tagRepository, CommentRepository commentRepository) {
        this.articleRepository = articleRepository;
        this.categoryRepository = categoryRepository;
        this.tagRepository = tagRepository;
        this.commentRepository = commentRepository;
    }

    @Transactional(readOnly = true)
    public Page<ArticleCard> listPublished(String keyword, String category, String tag, Boolean featured,
                                           String sort, int page, int size) {
        Specification<Article> specification = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("status"), ArticleStatus.PUBLISHED));
            appendKeyword(keyword, root, cb, predicates);
            appendCategory(category, root, cb, predicates);
            appendTag(tag, root, cb, predicates);
            if (featured != null) {
                predicates.add(cb.equal(root.get("featured"), featured));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Sort sortOrder = "popular".equalsIgnoreCase(sort)
                ? Sort.by(Sort.Direction.DESC, "viewCount").and(Sort.by(Sort.Direction.DESC, "publishedAt"))
                : Sort.by(Sort.Direction.DESC, "publishedAt").and(Sort.by(Sort.Direction.DESC, "createdAt"));
        Pageable pageable = PageRequest.of(Math.max(page, 0), clampSize(size), sortOrder);
        return articleRepository.findAll(specification, pageable).map(this::toCard);
    }

    @Transactional
    public ArticleDetail getAccessibleBySlug(String slug, User viewer) {
        Article article = articleRepository.findBySlug(slug)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "文章不存在或已被删除"));
        boolean canPreview = viewer != null && (viewer.getRole() == Role.ADMIN
                || article.getAuthor().getId().equals(viewer.getId()));
        if (article.getStatus() != ArticleStatus.PUBLISHED && !canPreview) {
            throw new ApiException(HttpStatus.NOT_FOUND, "文章不存在或尚未发布");
        }
        if (article.getStatus() == ArticleStatus.PUBLISHED) {
            article.setViewCount(article.getViewCount() + 1);
        }
        return toDetail(article);
    }

    @Transactional
    public ArticleDetail create(ArticleRequest request, User author) {
        Article article = new Article();
        article.setAuthor(author);
        applyRequest(article, request, author, true);
        article.setSlug(buildUniqueSlug(request.title()));
        article.setFeatured(author.getRole() == Role.ADMIN && Boolean.TRUE.equals(request.featured()));
        if (article.getStatus() == ArticleStatus.PUBLISHED) {
            article.setPublishedAt(Instant.now());
        }
        articleRepository.saveAndFlush(article);
        return toDetail(article);
    }

    @Transactional
    public ArticleDetail update(Long id, ArticleRequest request, User editor) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "文章不存在或已被删除"));
        requireOwnerOrAdmin(article, editor);
        applyRequest(article, request, editor, false);
        if (editor.getRole() == Role.ADMIN && request.featured() != null) {
            article.setFeatured(request.featured());
        }
        if (article.getStatus() == ArticleStatus.PUBLISHED && article.getPublishedAt() == null) {
            article.setPublishedAt(Instant.now());
        }
        articleRepository.saveAndFlush(article);
        return toDetail(article);
    }

    @Transactional
    public void delete(Long id, User operator) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "文章不存在或已被删除"));
        requireOwnerOrAdmin(article, operator);
        commentRepository.deleteByArticleId(id);
        article.getTags().clear();
        articleRepository.delete(article);
        articleRepository.flush();
    }

    @Transactional(readOnly = true)
    public Page<ArticleCard> listMine(User user, ArticleStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), clampSize(size),
                Sort.by(Sort.Direction.DESC, "updatedAt"));
        Page<Article> result = status == null
                ? articleRepository.findByAuthorId(user.getId(), pageable)
                : articleRepository.findByAuthorIdAndStatus(user.getId(), status, pageable);
        return result.map(this::toCard);
    }

    @Transactional(readOnly = true)
    public Page<Article> adminList(String keyword, ArticleStatus status, int page, int size) {
        Specification<Article> specification = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            appendKeyword(keyword, root, cb, predicates);
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Pageable pageable = PageRequest.of(Math.max(page, 0), clampSize(size),
                Sort.by(Sort.Direction.DESC, "updatedAt"));
        return articleRepository.findAll(specification, pageable);
    }

    private void applyRequest(Article article, ArticleRequest request, User actor, boolean creating) {
        String title = request.title().trim();
        String content = request.content().strip();
        article.setTitle(title);
        article.setContent(content);
        String summary = request.summary() == null ? "" : request.summary().trim();
        article.setSummary(summary.isBlank() ? makeSummary(content) : summary);
        String cover = request.coverImage() == null ? "" : request.coverImage().trim();
        article.setCoverImage(cover.isBlank() ? null : cover);
        article.setReadingTime(calculateReadingTime(content));
        article.setCategory(resolveCategory(request.categoryId()));
        Set<Tag> tags = resolveTags(request.tags());
        if (article.getTags() == null) {
            article.setTags(new LinkedHashSet<>());
        }
        article.getTags().clear();
        article.getTags().addAll(tags);
        if (creating) {
            article.setStatus(request.status() == null ? ArticleStatus.DRAFT : request.status());
            article.setViewCount(0);
        } else if (request.status() != null) {
            article.setStatus(request.status());
        }
    }

    private void appendKeyword(String keyword, jakarta.persistence.criteria.Root<Article> root,
                               jakarta.persistence.criteria.CriteriaBuilder cb, List<Predicate> predicates) {
        if (keyword == null || keyword.isBlank()) {
            return;
        }
        String pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
        predicates.add(cb.or(
                cb.like(cb.lower(root.get("title")), pattern),
                cb.like(cb.lower(root.get("summary")), pattern),
                cb.like(root.get("content"), pattern)
        ));
    }

    private void appendCategory(String category, jakarta.persistence.criteria.Root<Article> root,
                                jakarta.persistence.criteria.CriteriaBuilder cb, List<Predicate> predicates) {
        if (category == null || category.isBlank()) {
            return;
        }
        Join<Article, Category> join = root.join("category", JoinType.INNER);
        predicates.add(cb.equal(cb.lower(join.get("slug")), category.trim().toLowerCase(Locale.ROOT)));
    }

    private void appendTag(String tag, jakarta.persistence.criteria.Root<Article> root,
                           jakarta.persistence.criteria.CriteriaBuilder cb, List<Predicate> predicates) {
        if (tag == null || tag.isBlank()) {
            return;
        }
        Join<Article, Tag> join = root.join("tags", JoinType.INNER);
        String normalized = tag.trim().toLowerCase(Locale.ROOT);
        predicates.add(cb.or(cb.equal(cb.lower(join.get("slug")), normalized),
                cb.equal(cb.lower(join.get("name")), normalized)));
    }

    private Category resolveCategory(Long categoryId) {
        if (categoryId == null) {
            return null;
        }
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "所选分类不存在"));
    }

    private Set<Tag> resolveTags(Set<String> rawTags) {
        Map<String, String> namesByKey = new LinkedHashMap<>();
        if (rawTags != null) {
            for (String raw : rawTags) {
                if (raw == null) {
                    continue;
                }
                String name = raw.trim();
                if (name.isEmpty()) {
                    continue;
                }
                if (name.length() > 30) {
                    throw new ApiException(HttpStatus.BAD_REQUEST, "单个标签最多 30 个字符");
                }
                namesByKey.putIfAbsent(name.toLowerCase(Locale.ROOT), name);
            }
        }
        if (namesByKey.size() > 10) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "一篇文章最多添加 10 个标签");
        }
        Set<Tag> result = new LinkedHashSet<>();
        for (String name : namesByKey.values()) {
            Tag tag = tagRepository.findByNameIgnoreCase(name).orElseGet(() -> {
                Tag created = new Tag();
                created.setName(name);
                created.setSlug(SlugUtils.uniqueSlug(SlugUtils.slugify(name), tagRepository::existsBySlug));
                return tagRepository.save(created);
            });
            result.add(tag);
        }
        return result;
    }

    private String buildUniqueSlug(String title) {
        String base = SlugUtils.slugify(title);
        if (base.isBlank()) {
            base = "article";
        }
        return SlugUtils.uniqueSlug(base, articleRepository::existsBySlug);
    }

    private void requireOwnerOrAdmin(Article article, User actor) {
        if (!article.getAuthor().getId().equals(actor.getId()) && actor.getRole() != Role.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "只能管理自己发布的文章");
        }
    }

    private int calculateReadingTime(String content) {
        int nonWhitespace = content.replaceAll("\\s+", "").length();
        return Math.max(1, (int) Math.ceil(nonWhitespace / 400.0));
    }

    private String makeSummary(String content) {
        String plain = content
                .replaceAll("```[\\s\\S]*?```", " ")
                .replaceAll("!\\[[^\\]]*\\]\\([^)]*\\)", " ")
                .replaceAll("\\[([^\\]]+)\\]\\([^)]*\\)", "$1")
                .replaceAll("[#>*_`~\\-|]", " ")
                .replaceAll("\\s+", " ")
                .trim();
        if (plain.length() <= 140) {
            return plain;
        }
        return plain.substring(0, 140) + "…";
    }

    private int clampSize(int size) {
        return Math.min(Math.max(size, 1), 50);
    }

    private List<TagDto> tagDtos(Article article) {
        return article.getTags().stream().map(tag -> new TagDto(tag.getId(), tag.getName(), tag.getSlug())).toList();
    }

    public ArticleCard toCard(Article article) {
        Category category = article.getCategory();
        return new ArticleCard(article.getId(), article.getTitle(), article.getSlug(), article.getSummary(),
                article.getCoverImage(), article.getStatus(), article.isFeatured(), article.getViewCount(),
                article.getReadingTime(), article.getCreatedAt(), article.getUpdatedAt(), article.getPublishedAt(),
                article.getAuthor().getDisplayName(), article.getAuthor().getUsername(),
                category == null ? null : category.getName(), category == null ? null : category.getSlug(),
                category == null ? null : category.getColor(), tagDtos(article),
                commentRepository.countByArticleId(article.getId()));
    }

    public ArticleDetail toDetail(Article article) {
        Category category = article.getCategory();
        return new ArticleDetail(article.getId(), article.getTitle(), article.getSlug(), article.getSummary(),
                article.getContent(), article.getCoverImage(), article.getStatus(), article.isFeatured(),
                article.getViewCount(), article.getReadingTime(), article.getCreatedAt(), article.getUpdatedAt(),
                article.getPublishedAt(), article.getAuthor().getDisplayName(), article.getAuthor().getUsername(),
                category == null ? null : category.getName(), category == null ? null : category.getSlug(),
                category == null ? null : category.getColor(), tagDtos(article),
                commentRepository.countByArticleId(article.getId()));
    }
}
