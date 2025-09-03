package com.example.newsaggregator.service.impl;

import com.example.newsaggregator.model.Category;
import com.example.newsaggregator.model.Post;
import com.example.newsaggregator.model.PostStatus;
import com.example.newsaggregator.repository.PostRepository;
import com.example.newsaggregator.service.FileStorageService;
import com.example.newsaggregator.service.PostService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final FileStorageService fileStorageService;

    public PostServiceImpl(PostRepository postRepository, FileStorageService fileStorageService) {
        this.postRepository = postRepository;
        this.fileStorageService = fileStorageService;
    }

    @Override
    @Transactional
    public Post createPost(Post post) {
        post.setStatus(PostStatus.PUBLISHED); // Default to PUBLISHED on creation
        return postRepository.save(post);
    }

    @Override
    @Transactional
    public Post updatePost(Long postId, Post postDetails) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found with id " + postId));

        // Update fields
        post.setTitle(postDetails.getTitle());
        post.setContent(postDetails.getContent());
        post.setSourceUrl(postDetails.getSourceUrl());
        post.setCategory(postDetails.getCategory());
        post.setImagePath(postDetails.getImagePath()); // Ensure imagePath is updated

        return postRepository.save(post);
    }

    @Override
    @Transactional
    public void deletePost(Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found with id " + postId));
        if (post.getImagePath() != null) {
            fileStorageService.deleteFile(post.getImagePath());
        }
        postRepository.delete(post);
    }

    @Override
    public Optional<Post> getPostById(Long postId) {
        return postRepository.findById(postId);
    }

    @Override
    public Page<Post> listPosts(Category category, String authorUsername, String query, Instant startDate, Instant endDate, Pageable pageable) {
        if (category != null) {
            return postRepository.findByCategory(category, pageable);
        } else if (authorUsername != null && !authorUsername.isEmpty()) {
            return postRepository.findByAuthorUsername(authorUsername, pageable);
        } else if (query != null && !query.isEmpty()) {
            return postRepository.findByTitleContainingIgnoreCase(query, pageable);
        } else {
            return postRepository.findAll(pageable);
        }
    }
}
