package com.example.newsaggregator.service;

import com.example.newsaggregator.model.Bookmark;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Set;

public interface BookmarkService {
    void addBookmark(Long articleId, String username);
    void removeBookmark(Long articleId, String username);
    Page<Bookmark> findBookmarksByUser(String username, Pageable pageable);
    Set<Long> getBookmarkedArticleIds(String username);
}