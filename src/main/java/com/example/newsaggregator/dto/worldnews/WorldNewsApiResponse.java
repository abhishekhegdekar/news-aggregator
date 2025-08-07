package com.example.newsaggregator.dto.worldnews;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class WorldNewsApiResponse {
    private List<WorldApiArticle> news;
}