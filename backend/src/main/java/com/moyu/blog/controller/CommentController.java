package com.moyu.blog.controller;

import com.moyu.blog.dto.ContentDtos.CommentDto;
import com.moyu.blog.dto.ContentDtos.CommentRequest;
import com.moyu.blog.service.CommentService;
import com.moyu.blog.service.CurrentUserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CommentController {

    private final CommentService commentService;
    private final CurrentUserService currentUserService;

    public CommentController(CommentService commentService, CurrentUserService currentUserService) {
        this.commentService = commentService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/articles/{slug}/comments")
    public List<CommentDto> list(@PathVariable String slug) {
        return commentService.listForArticle(slug, currentUserService.currentOrNull());
    }

    @PostMapping("/articles/{slug}/comments")
    public ResponseEntity<CommentDto> add(@PathVariable String slug, @Valid @RequestBody CommentRequest request) {
        CommentDto dto = commentService.add(slug, request, currentUserService.requireUser());
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @DeleteMapping("/comments/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        commentService.delete(id, currentUserService.requireUser());
        return ResponseEntity.noContent().build();
    }
}
