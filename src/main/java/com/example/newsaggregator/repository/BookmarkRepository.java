package com.example.newsaggregator.repository;

import com.example.newsaggregator.model.Bookmark;
import com.example.newsaggregator.model.NewsArticle;
import com.example.newsaggregator.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {

    // Finds all bookmarks for a user, ordered by newest first.
    Page<Bookmark> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);

    // Checks if a specific article is already bookmarked by a user.
    boolean existsByUserAndNewsArticle(User user, NewsArticle newsArticle);

    // Deletes a bookmark for a specific user and article.
    void deleteByUserAndNewsArticle(User user, NewsArticle newsArticle);
}