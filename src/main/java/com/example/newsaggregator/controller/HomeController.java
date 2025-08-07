package com.example.newsaggregator.controller;

import com.example.newsaggregator.model.Category;
import com.example.newsaggregator.model.NewsArticle;
import com.example.newsaggregator.service.BookmarkService;
import com.example.newsaggregator.service.NewsService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Collections;
import java.util.Set;

@Controller
@AllArgsConstructor
public class HomeController {

    private final NewsService newsService;
    private final BookmarkService bookmarkService;

    @GetMapping({"/", "/home"})
    public String home() {
        // Redirect to the GENERAL category by default.
        return "redirect:/trending/GENERAL";
    }

    @GetMapping("/trending/{category}")
    public String trendingByCategory(@PathVariable("category") String categoryString,
                                     Model model,
                                     @RequestParam(defaultValue = "0") int page,
                                     @AuthenticationPrincipal UserDetails userDetails) {
        Category category;
        try {
            category = Category.valueOf(categoryString.toUpperCase());
        } catch (IllegalArgumentException e) {
            // If the category in the URL is invalid, redirect to the default.
            return "redirect:/trending/GENERAL";
        }

        // === FIX: Fetch fresh news for the selected category every time ===
        newsService.fetchAndSaveNewsForCategory(category);

        // Now, get the articles from our database (including the newly fetched ones)
        Page<NewsArticle> articlePage = newsService.getArticlesByCategory(category, PageRequest.of(page, 12));

        Set<Long> bookmarkedIds = (userDetails != null)
                ? bookmarkService.getBookmarkedArticleIds(userDetails.getUsername())
                : Collections.emptySet();

        model.addAttribute("articlePage", articlePage);
        model.addAttribute("category", category.name());
        model.addAttribute("currentPage", page);
        model.addAttribute("bookmarkedIds", bookmarkedIds);

        return "home";
    }
}
