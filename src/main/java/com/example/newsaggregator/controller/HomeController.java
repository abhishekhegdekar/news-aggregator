package com.example.newsaggregator.controller;

import com.example.newsaggregator.model.Category;
import com.example.newsaggregator.model.NewsArticle;
import com.example.newsaggregator.service.NewsService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@AllArgsConstructor
public class HomeController {

    private final NewsService newsService;

    @GetMapping({"/", "/home"})
    public String home() {
        // Fetch news for the general category once on first load
        newsService.fetchAndSaveNewsForCategory(Category.GENERAL);
        return "redirect:/trending/GENERAL";
    }

    @GetMapping("/trending/{category}")
    public String trendingByCategory(@PathVariable("category") String categoryString,
                                     Model model,
                                     @RequestParam(defaultValue = "0") int page) {
        Category category = Category.valueOf(categoryString.toUpperCase());
        Page<NewsArticle> articlePage = newsService.getArticlesByCategory(category, PageRequest.of(page, 12)); // 12 articles for a 3x3 grid
        model.addAttribute("articlePage", articlePage);
        model.addAttribute("category", category.name());
        model.addAttribute("currentPage", page);
        return "home";
    }
}