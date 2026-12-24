package com.moyu.blog.dto;

import com.moyu.blog.domain.ArticleStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;

public final class ContentDtos {

    private ContentDtos() {
    }

    public record CategoryRequest(
            @NotBlank(message = "分类名称不能为空") @Size(max = 50, message = "分类名称最多 50 个字符") String name,
            @Size(max = 60, message = "分类标识最多 60 个字符") String slug,
            @Size(max = 200, message = "分类描述最多 200 个字符") String description,
            @Size(max = 20, message = "颜色值过长") String color
    ) {
    }

    public record TagRequest(
            @NotBlank(message = "标签名称不能为空") @Size(max = 40, message = "标签名称最多 40 个字符") String name,
            @Size(max = 60, message = "标签标识最多 60 个字符") String slug
    ) {
    }

    public record CategoryDto(Long id, String name, String slug, String description, String color,
                              long articleCount) {
    }

    public record TagDto(Long id, String name, String slug, long articleCount) {
    }

    public record CommentRequest(
            @NotBlank(message = "评论内容不能为空") @Size(max = 1000, message = "评论最多 1000 个字符") String content
    ) {
    }

    public record CommentDto(Long id, String content, Long articleId, String articleTitle, String articleSlug,
                             String authorUsername, String authorDisplayName, Instant createdAt) {
    }

    public record SearchResponse(List<ArticleDtos.ArticleCard> articles, long totalArticles,
                                 int articlePage, int articleTotalPages,
                                 List<CommentDto> comments, long totalComments,
                                 int commentPage, int commentTotalPages) {
    }
}
