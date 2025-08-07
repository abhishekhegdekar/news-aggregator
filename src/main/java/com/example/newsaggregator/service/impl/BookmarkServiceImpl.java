package com.example.newsaggregator.service.impl;

import com.example.newsaggregator.model.Bookmark;
import com.example.newsaggregator.model.NewsArticle;
import com.example.newsaggregator.model.User;
import com.example.newsaggregator.repository.BookmarkRepository;
import com.example.newsaggregator.repository.NewsArticleRepository;
import com.example.newsaggregator.repository.UserRepository;
import com.example.newsaggregator.service.BookmarkService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class BookmarkServiceImpl implements BookmarkService {

    private final BookmarkRepository bookmarkRepository;
    private final UserRepository userRepository;
    private final NewsArticleRepository newsArticleRepository;

    @Override
    @Transactional
    public void addBookmark(Long articleId, String username) {
        User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
        NewsArticle article = newsArticleRepository.findById(articleId).orElseThrow(() -> new RuntimeException("Article not found"));

        if (!bookmarkRepository.existsByUserAndNewsArticle(user, article)) {
            Bookmark bookmark = new Bookmark();
            bookmark.setUser(user);
            bookmark.setNewsArticle(article);
            bookmark.setCreatedAt(LocalDateTime.now());
            bookmarkRepository.save(bookmark);
        }
    }

    @Override
    @Transactional
    public void removeBookmark(Long articleId, String username) {
        User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
        NewsArticle article = newsArticleRepository.findById(articleId).orElseThrow(() -> new RuntimeException("Article not found"));
        bookmarkRepository.deleteByUserAndNewsArticle(user, article);
    }

    @Override
    public Page<Bookmark> findBookmarksByUser(String username, Pageable pageable) {
        User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
        return bookmarkRepository.findByUserOrderByCreatedAtDesc(user, pageable);
    }

    @Override
    public Set<Long> getBookmarkedArticleIds(String username) {
        if (username == null) return Collections.emptySet();
        return userRepository.findByUsername(username)
            .map(user -> bookmarkRepository.findByUserOrderByCreatedAtDesc(user, Pageable.unpaged())
                .getContent().stream()
                .map(bookmark -> bookmark.getNewsArticle().getId())
                .collect(Collectors.toSet()))
            .orElse(Collections.emptySet());
    }
}