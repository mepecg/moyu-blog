package com.moyu.blog.repository;

import com.moyu.blog.domain.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByArticleIdOrderByCreatedAtDesc(Long articleId);

    long countByArticleId(Long articleId);

    long countByUserId(Long userId);

    @Modifying
    @Query("delete from Comment c where c.article.id = :articleId")
    void deleteByArticleId(@Param("articleId") Long articleId);

    List<Comment> findTop6ByOrderByCreatedAtDesc();

    @Query("""
            select c from Comment c
            where c.article.status = com.moyu.blog.domain.ArticleStatus.PUBLISHED
              and (:keyword is null
               or c.content like concat('%', :keyword, '%')
               or lower(c.article.title) like lower(concat('%', :keyword, '%'))
               or lower(c.user.username) like lower(concat('%', :keyword, '%'))
               or lower(c.user.displayName) like lower(concat('%', :keyword, '%')))
            """)
    Page<Comment> search(@Param("keyword") String keyword, Pageable pageable);

    @Query("""
            select c from Comment c
            where :keyword is null
               or c.content like concat('%', :keyword, '%')
               or lower(c.article.title) like lower(concat('%', :keyword, '%'))
               or lower(c.user.username) like lower(concat('%', :keyword, '%'))
               or lower(c.user.displayName) like lower(concat('%', :keyword, '%'))
            """)
    Page<Comment> searchAll(@Param("keyword") String keyword, Pageable pageable);
}
