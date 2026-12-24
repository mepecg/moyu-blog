package com.moyu.blog.service;

import com.moyu.blog.dto.ArticleDtos.ArticleCard;
import com.moyu.blog.dto.ContentDtos.CommentDto;
import com.moyu.blog.dto.ContentDtos.SearchResponse;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SearchService {

    private final ArticleService articleService;
    private final CommentService commentService;

    public SearchService(ArticleService articleService, CommentService commentService) {
        this.articleService = articleService;
        this.commentService = commentService;
    }

    @Transactional(readOnly = true)
    public SearchResponse search(String keyword, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 20);
        String trimmed = keyword == null ? "" : keyword.trim();
        if (trimmed.isEmpty()) {
            return new SearchResponse(List.of(), 0, safePage, 0, List.of(), 0, safePage, 0);
        }
        Page<ArticleCard> articles = articleService.listPublished(trimmed, null, null, null, "latest", safePage, safeSize);
        Page<CommentDto> comments = commentService.search(trimmed, safePage, safeSize);
        return new SearchResponse(articles.getContent(), articles.getTotalElements(), articles.getNumber(),
                articles.getTotalPages(), comments.getContent(), comments.getTotalElements(), comments.getNumber(),
                comments.getTotalPages());
    }
}
