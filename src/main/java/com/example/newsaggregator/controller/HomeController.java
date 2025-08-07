package com.example.newsaggregator.controller;

import com.example.newsaggregator.model.Category;
import com.example.newsaggregator.model.NewsArticle;
import com.example.newsaggregator.service.BookmarkService; // Import BookmarkService
import com.example.newsaggregator.service.NewsService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal; // Import annotation
import org.springframework.security.core.userdetails.UserDetails; // Import UserDetails
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Collections; // Import Collections
import java.util.Set; // Import Set

@Controller
@AllArgsConstructor
public class HomeController {

    private final NewsService newsService;
    private final BookmarkService bookmarkService; // Add BookmarkService

    @GetMapping({"/", "/home"})
    public String home() {
        newsService.fetchAndSaveNewsForCategory(Category.GENERAL);
        return "redirect:/trending/GENERAL";
    }

    @GetMapping("/trending/{category}")
    public String trendingByCategory(@PathVariable("category") String categoryString,
                                     Model model,
                                     @RequestParam(defaultValue = "0") int page,
                                     @AuthenticationPrincipal UserDetails userDetails) { // Get logged-in user
        Category category = Category.valueOf(categoryString.toUpperCase());
        Page<NewsArticle> articlePage = newsService.getArticlesByCategory(category, PageRequest.of(page, 12)); // This is correct for 12 tiles

        // --- NEW: Get the set of bookmarked article IDs for the current user ---
        Set<Long> bookmarkedIds = (userDetails != null)
                ? bookmarkService.getBookmarkedArticleIds(userDetails.getUsername())
                : Collections.emptySet();

        model.addAttribute("articlePage", articlePage);
        model.addAttribute("category", category.name());
        model.addAttribute("currentPage", page);
        model.addAttribute("bookmarkedIds", bookmarkedIds); // Add the set to the model

        return "home";
    }
}