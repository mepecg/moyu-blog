package com.moyu.blog.dto;

import com.moyu.blog.domain.ArticleStatus;
import com.moyu.blog.domain.Role;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;

public final class AdminDtos {

    private AdminDtos() {
    }

    public record UserAdminDto(Long id, String username, String email, String displayName, Role role,
                               boolean enabled, Instant createdAt, long articleCount, long commentCount) {
    }

    public record UserUpdateRequest(Boolean enabled, Role role) {
    }

    public record OverviewDto(long userCount, long articleCount, long publishedCount, long draftCount,
                              long categoryCount, long tagCount, long commentCount, long totalViews,
                              List<AdminArticleDto> recentArticles, List<AdminCommentDto> recentComments) {
    }

    public record AdminArticleDto(Long id, String title, String slug, ArticleStatus status, boolean featured,
                                  long viewCount, long commentCount, String authorName, String categoryName,
                                  Instant createdAt, Instant updatedAt) {
    }

    public record AdminCommentDto(Long id, String content, Long articleId, String articleTitle, String articleSlug,
                                  String authorUsername, String authorDisplayName, Instant createdAt) {
    }
}
