package com.example.newsaggregator.dto.worldnews;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class WorldApiArticle {
    private String title;
    private String text; // Corresponds to 'description'
    private String url;
    @JsonProperty("image") // The API uses 'image', not 'urlToImage'
    private String imageUrl;
    private String[] authors;
    @JsonProperty("publish_date")
    private String publishDate;
}