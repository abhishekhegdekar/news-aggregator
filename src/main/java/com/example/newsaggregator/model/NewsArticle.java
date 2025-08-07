package com.example.newsaggregator.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "news_articles")
public class NewsArticle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 512)
    private String title;

    // Increased length from 1024 to 2048
    @Column(length = 2048)
    private String description;

    @Column(nullable = false, length = 512, unique = true)
    private String url;

    // Increased length from default 255 to 1024
    @Column(length = 1024)
    private String imageUrl;

    private String author;

    private LocalDateTime publishedAt;

    @Lob // @Lob maps to a TEXT type, which is good for long content
    private String content;

    private String sourceName;

    @Enumerated(EnumType.STRING)
    private Category category;

    private LocalDateTime createdAt;
}
