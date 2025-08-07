package com.example.newsaggregator.controller;

import com.example.newsaggregator.model.Bookmark;
import com.example.newsaggregator.service.BookmarkService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@AllArgsConstructor
public class BookmarkController {

    private final BookmarkService bookmarkService;

    @GetMapping("/bookmarks")
    public String viewBookmarks(Model model, @RequestParam(defaultValue = "0") int page, @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return "redirect:/login";
        }
        Page<Bookmark> bookmarkPage = bookmarkService.findBookmarksByUser(userDetails.getUsername(), PageRequest.of(page, 9));
        model.addAttribute("bookmarkPage", bookmarkPage);
        model.addAttribute("currentPage", page);
        return "bookmarks";
    }

    @PostMapping("/bookmarks/add/{articleId}")
    public ResponseEntity<?> addBookmark(@PathVariable Long articleId, @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) return ResponseEntity.status(401).build();
        bookmarkService.addBookmark(articleId, userDetails.getUsername());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/bookmarks/remove/{articleId}")
    public ResponseEntity<?> removeBookmark(@PathVariable Long articleId, @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) return ResponseEntity.status(401).build();
        bookmarkService.removeBookmark(articleId, userDetails.getUsername());
        return ResponseEntity.ok().build();
    }
}