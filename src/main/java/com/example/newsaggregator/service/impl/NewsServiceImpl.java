package com.example.newsaggregator.service.impl;

import com.example.newsaggregator.dto.newsapi.ApiArticle;
import com.example.newsaggregator.dto.newsapi.NewsApiResponse;
import com.example.newsaggregator.dto.worldnews.WorldApiArticle;
import com.example.newsaggregator.dto.worldnews.WorldNewsApiResponse;
import com.example.newsaggregator.model.Category;
import com.example.newsaggregator.model.NewsArticle;
import com.example.newsaggregator.repository.NewsArticleRepository;
import com.example.newsaggregator.service.NewsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;

@Service
@Slf4j
public class NewsServiceImpl implements NewsService {

    private final NewsArticleRepository newsArticleRepository;
    private final RestTemplate restTemplate;

    // --- API Keys from application.properties ---
    @Value("${newsapi.key}")
    private String newsApiKey;
    @Value("${worldnewsapi.key}")
    private String worldNewsApiKey; // New key

    // --- API URLs ---
    private static final String NEWS_API_URL = "https://newsapi.org/v2/top-headlines?country=us&category={category}&apiKey={apiKey}";
    private static final String WORLD_NEWS_API_URL = "https://api.worldnewsapi.com/search-news?text={category}&api-key={apiKey}"; // New URL

    public NewsServiceImpl(NewsArticleRepository newsArticleRepository, RestTemplate restTemplate) {
        this.newsArticleRepository = newsArticleRepository;
        this.restTemplate = restTemplate;
    }

    /**
     * This is the main method that now calls both API fetchers.
     */
    @Override
    public void fetchAndSaveNewsForCategory(Category category) {
        fetchFromNewsApi(category);
        fetchFromWorldNewsApi(category); // Call the new fetcher
    }

    /**
     * Fetches from the original newsapi.org
     */
    private void fetchFromNewsApi(Category category) {
        log.info("Fetching from newsapi.org for category: {}", category.name());
        try {
            NewsApiResponse response = restTemplate.getForObject(NEWS_API_URL, NewsApiResponse.class, category.name().toLowerCase(), newsApiKey);
            if (response != null && response.getArticles() != null) {
                for (ApiArticle apiArticle : response.getArticles()) {
                    if (!newsArticleRepository.findByUrl(apiArticle.getUrl()).isPresent()) {
                        NewsArticle newsArticle = new NewsArticle();
                        newsArticle.setTitle(apiArticle.getTitle());
                        newsArticle.setDescription(apiArticle.getDescription());
                        newsArticle.setUrl(apiArticle.getUrl());
                        newsArticle.setImageUrl(apiArticle.getUrlToImage());
                        newsArticle.setAuthor(apiArticle.getAuthor());
                        newsArticle.setPublishedAt(apiArticle.getPublishedAt() != null ? apiArticle.getPublishedAt().toLocalDateTime() : LocalDateTime.now());
                        newsArticle.setSourceName(apiArticle.getSource() != null ? apiArticle.getSource().getName() : "NewsAPI.org");
                        newsArticle.setCategory(category);
                        newsArticle.setCreatedAt(LocalDateTime.now());
                        newsArticleRepository.save(newsArticle);
                    }
                }
            }
        } catch (Exception e) {
            log.error("Error fetching from newsapi.org: {}", e.getMessage());
        }
    }

    /**
     * NEW: Fetches from worldnewsapi.com
     */
    private void fetchFromWorldNewsApi(Category category) {
        log.info("Fetching from worldnewsapi.com for category: {}", category.name());
        try {
            WorldNewsApiResponse response = restTemplate.getForObject(WORLD_NEWS_API_URL, WorldNewsApiResponse.class, category.name().toLowerCase(), worldNewsApiKey);
            if (response != null && response.getNews() != null) {
                for (WorldApiArticle worldArticle : response.getNews()) {
                    if (worldArticle.getUrl() != null && !newsArticleRepository.findByUrl(worldArticle.getUrl()).isPresent()) {
                        NewsArticle newsArticle = new NewsArticle();
                        newsArticle.setTitle(worldArticle.getTitle());
                        newsArticle.setDescription(worldArticle.getText());
                        newsArticle.setUrl(worldArticle.getUrl());
                        newsArticle.setImageUrl(worldArticle.getImageUrl());
                        if (worldArticle.getAuthors() != null && worldArticle.getAuthors().length > 0) {
                            newsArticle.setAuthor(String.join(", ", worldArticle.getAuthors()));
                        }
                        // Handle different date format from this API
                        try {
                            newsArticle.setPublishedAt(LocalDateTime.parse(worldArticle.getPublishDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                        } catch (DateTimeParseException e) {
                            newsArticle.setPublishedAt(LocalDateTime.now());
                        }
                        newsArticle.setSourceName("World News API");
                        newsArticle.setCategory(category);
                        newsArticle.setCreatedAt(LocalDateTime.now());
                        newsArticleRepository.save(newsArticle);
                    }
                }
            }
        } catch (Exception e) {
            log.error("Error fetching from worldnewsapi.com: {}", e.getMessage());
        }
    }

    @Override
    public Page<NewsArticle> getArticlesByCategory(Category category, Pageable pageable) {
        return newsArticleRepository.findByCategoryOrderByPublishedAtDesc(category, pageable);
    }
}