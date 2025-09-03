package com.example.newsaggregator.service;

import com.example.newsaggregator.model.Category;
import com.example.newsaggregator.model.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;

import java.time.Instant;
import java.util.Optional;

public interface PostService {
    @PreAuthorize("isAuthenticated()")
    Post createPost(Post post);
    @PreAuthorize("hasRole('ADMIN') or @ownership.isOwner(#postId, authentication.name)")
    Post updatePost(Long postId, Post post);
    @PreAuthorize("hasRole('ADMIN') or @ownership.isOwner(#postId, authentication.name)")
    void deletePost(Long postId);
    Optional<Post> getPostById(Long postId);
    Page<Post> listPosts(Category category, String authorUsername, String query, Instant startDate, Instant endDate, Pageable pageable);
}
