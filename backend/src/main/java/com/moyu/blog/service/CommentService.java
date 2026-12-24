package com.moyu.blog.service;

import com.moyu.blog.domain.Article;
import com.moyu.blog.domain.ArticleStatus;
import com.moyu.blog.domain.Comment;
import com.moyu.blog.domain.Role;
import com.moyu.blog.domain.User;
import com.moyu.blog.dto.AdminDtos.AdminCommentDto;
import com.moyu.blog.dto.ContentDtos.CommentDto;
import com.moyu.blog.dto.ContentDtos.CommentRequest;
import com.moyu.blog.exception.ApiException;
import com.moyu.blog.repository.ArticleRepository;
import com.moyu.blog.repository.CommentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final ArticleRepository articleRepository;

    public CommentService(CommentRepository commentRepository, ArticleRepository articleRepository) {
        this.commentRepository = commentRepository;
        this.articleRepository = articleRepository;
    }

    @Transactional(readOnly = true)
    public List<CommentDto> listForArticle(String slug, User viewer) {
        Article article = articleRepository.findBySlug(slug)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "文章不存在或已被删除"));
        boolean canPreview = viewer != null && (viewer.getRole() == Role.ADMIN
                || article.getAuthor().getId().equals(viewer.getId()));
        if (article.getStatus() != ArticleStatus.PUBLISHED && !canPreview) {
            throw new ApiException(HttpStatus.NOT_FOUND, "文章不存在或尚未发布");
        }
        return commentRepository.findByArticleIdOrderByCreatedAtDesc(article.getId()).stream().map(this::toDto).toList();
    }

    @Transactional
    public CommentDto add(String slug, CommentRequest request, User user) {
        Article article = articleRepository.findBySlug(slug)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "文章不存在或已被删除"));
        if (article.getStatus() != ArticleStatus.PUBLISHED) {
            throw new ApiException(HttpStatus.NOT_FOUND, "文章不存在或尚未发布");
        }
        String content = request.content().trim();
        if (content.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "评论内容不能为空");
        }
        Comment comment = new Comment();
        comment.setContent(content);
        comment.setArticle(article);
        comment.setUser(user);
        commentRepository.saveAndFlush(comment);
        return toDto(comment);
    }

    @Transactional
    public void delete(Long id, User operator) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "评论不存在或已被删除"));
        if (!comment.getUser().getId().equals(operator.getId()) && operator.getRole() != Role.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "只能删除自己的评论");
        }
        commentRepository.delete(comment);
        commentRepository.flush();
    }

    @Transactional(readOnly = true)
    public Page<CommentDto> search(String keyword, int page, int size) {
        return commentRepository.search(trimToNull(keyword), pageable(page, size)).map(this::toDto);
    }

    @Transactional(readOnly = true)
    public Page<AdminCommentDto> searchAdmin(String keyword, int page, int size) {
        return commentRepository.searchAll(trimToNull(keyword), pageable(page, size)).map(this::toAdminDto);
    }

    public CommentDto toDto(Comment comment) {
        Article article = comment.getArticle();
        User user = comment.getUser();
        return new CommentDto(comment.getId(), comment.getContent(), article.getId(), article.getTitle(),
                article.getSlug(), user.getUsername(), user.getDisplayName(), comment.getCreatedAt());
    }

    public AdminCommentDto toAdminDto(Comment comment) {
        Article article = comment.getArticle();
        User user = comment.getUser();
        return new AdminCommentDto(comment.getId(), comment.getContent(), article.getId(), article.getTitle(),
                article.getSlug(), user.getUsername(), user.getDisplayName(), comment.getCreatedAt());
    }

    private Pageable pageable(int page, int size) {
        return PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
                Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
