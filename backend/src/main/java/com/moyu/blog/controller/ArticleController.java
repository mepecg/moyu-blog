package com.moyu.blog.controller;

import com.moyu.blog.domain.ArticleStatus;
import com.moyu.blog.dto.ArticleDtos.ArticleCard;
import com.moyu.blog.dto.ArticleDtos.ArticleDetail;
import com.moyu.blog.dto.ArticleDtos.ArticleRequest;
import com.moyu.blog.service.ArticleService;
import com.moyu.blog.service.CurrentUserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ArticleController {

    private final ArticleService articleService;
    private final CurrentUserService currentUserService;

    public ArticleController(ArticleService articleService, CurrentUserService currentUserService) {
        this.articleService = articleService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/articles")
    public Page<ArticleCard> list(@RequestParam(required = false) String keyword,
                                  @RequestParam(required = false) String category,
                                  @RequestParam(required = false) String tag,
                                  @RequestParam(required = false) Boolean featured,
                                  @RequestParam(defaultValue = "latest") String sort,
                                  @RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "9") int size) {
        return articleService.listPublished(keyword, category, tag, featured, sort, page, size);
    }

    @GetMapping("/articles/{slug}")
    public ArticleDetail detail(@PathVariable String slug) {
        return articleService.getAccessibleBySlug(slug, currentUserService.currentOrNull());
    }

    @PostMapping("/articles")
    public ResponseEntity<ArticleDetail> create(@Valid @RequestBody ArticleRequest request) {
        ArticleDetail detail = articleService.create(request, currentUserService.requireUser());
        return ResponseEntity.status(HttpStatus.CREATED).body(detail);
    }

    @PutMapping("/articles/{id}")
    public ArticleDetail update(@PathVariable Long id, @Valid @RequestBody ArticleRequest request) {
        return articleService.update(id, request, currentUserService.requireUser());
    }

    @DeleteMapping("/articles/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        articleService.delete(id, currentUserService.requireUser());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me/articles")
    public Page<ArticleCard> mine(@RequestParam(required = false) ArticleStatus status,
                                  @RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "10") int size) {
        return articleService.listMine(currentUserService.requireUser(), status, page, size);
    }
}
