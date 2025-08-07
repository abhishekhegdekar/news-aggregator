package com.example.newsaggregator.dto.newsapi;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.time.ZonedDateTime;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ApiArticle {
    private Source source;
    private String author;
    private String title;
    private String description;
    private String url;
    private String urlToImage;
    private ZonedDateTime publishedAt;
    private String content;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Source {
        private String name;
    }
}