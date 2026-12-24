package com.moyu.blog.repository;

import com.moyu.blog.domain.Article;
import com.moyu.blog.domain.ArticleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ArticleRepository extends JpaRepository<Article, Long>, JpaSpecificationExecutor<Article> {

    boolean existsBySlug(String slug);

    Optional<Article> findBySlug(String slug);

    long countByStatus(ArticleStatus status);

    long countByAuthorId(Long authorId);

    long countByCategoryId(Long categoryId);

    long countByTagsId(Long tagId);

    long countByStatusAndCategoryId(ArticleStatus status, Long categoryId);

    long countByStatusAndTagsId(ArticleStatus status, Long tagId);

    Page<Article> findByAuthorId(Long authorId, Pageable pageable);

    Page<Article> findByAuthorIdAndStatus(Long authorId, ArticleStatus status, Pageable pageable);

    @Query("select coalesce(sum(a.viewCount), 0) from Article a")
    long sumViewCount();

    List<Article> findTop6ByOrderByCreatedAtDesc();

    List<Article> findTop6ByStatusOrderByPublishedAtDesc(ArticleStatus status);
}
