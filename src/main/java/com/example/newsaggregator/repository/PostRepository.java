package com.example.newsaggregator.repository;

import com.example.newsaggregator.model.Category;
import com.example.newsaggregator.model.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    Page<Post> findByCategory(Category c, Pageable p);
    Page<Post> findByAuthorUsername(String u, Pageable p);
    Page<Post> findByTitleContainingIgnoreCase(String q, Pageable p);
}
