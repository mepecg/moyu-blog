package com.moyu.blog.dto;

import com.moyu.blog.domain.ArticleStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;
import java.util.Set;

public final class ArticleDtos {

    private ArticleDtos() {
    }

    public record ArticleRequest(
            @NotBlank(message = "文章标题不能为空") @Size(max = 180, message = "标题最多 180 个字符") String title,
            @NotBlank(message = "文章正文不能为空") @Size(max = 100000, message = "正文过长，最多 100000 个字符") String content,
            @Size(max = 600, message = "摘要最多 600 个字符") String summary,
            @Size(max = 500, message = "封面地址最多 500 个字符") String coverImage,
            Long categoryId,
            Set<@Size(max = 30, message = "单个标签最多 30 个字符") String> tags,
            ArticleStatus status,
            Boolean featured
    ) {
    }

    public record TagDto(Long id, String name, String slug) {
    }

    public record ArticleCard(
            Long id, String title, String slug, String summary, String coverImage,
            ArticleStatus status, boolean featured, long viewCount, int readingTime,
            Instant createdAt, Instant updatedAt, Instant publishedAt,
            String authorName, String authorUsername,
            String categoryName, String categorySlug, String categoryColor,
            List<TagDto> tags, long commentCount
    ) {
    }

    public record ArticleDetail(
            Long id, String title, String slug, String summary, String content, String coverImage,
            ArticleStatus status, boolean featured, long viewCount, int readingTime,
            Instant createdAt, Instant updatedAt, Instant publishedAt,
            String authorName, String authorUsername,
            String categoryName, String categorySlug, String categoryColor,
            List<TagDto> tags, long commentCount
    ) {
    }
}
