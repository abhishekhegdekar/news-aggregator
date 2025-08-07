package com.example.newsaggregator.repository;

import com.example.newsaggregator.model.Category;
import com.example.newsaggregator.model.NewsArticle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface NewsArticleRepository extends JpaRepository<NewsArticle, Long> {

    // Finds a news article by its unique URL to prevent duplicates.
    Optional<NewsArticle> findByUrl(String url);

    // Finds all articles in a category, ordered by the newest first.
    Page<NewsArticle> findByCategoryOrderByPublishedAtDesc(Category category, Pageable pageable);

    // Deletes articles older than a specific date for cleanup.
    void deleteByCreatedAtBefore(LocalDateTime cutoffDate);
}