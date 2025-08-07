package com.example.newsaggregator.service;

import com.example.newsaggregator.model.Category;
import com.example.newsaggregator.model.NewsArticle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NewsService {
    void fetchAndSaveNewsForCategory(Category category);
    Page<NewsArticle> getArticlesByCategory(Category category, Pageable pageable);
}