package com.example.newsaggregator.controller;

import com.example.newsaggregator.dto.PostForm;
import com.example.newsaggregator.model.Category;
import com.example.newsaggregator.model.Post;
import com.example.newsaggregator.service.FileStorageService;
import com.example.newsaggregator.service.PostService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.Instant;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Controller
@RequestMapping("/posts")
public class PostsController {

    private final PostService postService;
    private final FileStorageService fileStorageService;

    public PostsController(PostService postService, FileStorageService fileStorageService) {
        this.postService = postService;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping
    public String listPosts(
            Model model,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Category category,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String q,
            Principal principal) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        String authorUsername = (author != null && author.equals("me") && principal != null) ? principal.getName() : author;

        Page<Post> postPage = postService.listPosts(category, authorUsername, q, null, null, pageable);

        model.addAttribute("postPage", postPage);
        model.addAttribute("categories", Category.values());
        model.addAttribute("selectedCategory", category);
        model.addAttribute("authorFilter", author);
        model.addAttribute("query", q);

        if (postPage.getTotalPages() > 0) {
            model.addAttribute("pageNumbers", IntStream.rangeClosed(1, postPage.getTotalPages()).boxed().collect(Collectors.toList()));
        }

        return "posts/index";
    }

    @GetMapping("/new")
    @PreAuthorize("isAuthenticated()")
    public String showCreateForm(Model model) {
        model.addAttribute("postForm", new PostForm());
        model.addAttribute("categories", Category.values());
        return "posts/new";
    }

    @PostMapping(consumes = "multipart/form-data", produces = "text/html")
    @PreAuthorize("isAuthenticated()")
    public String createPost(
            @Valid @ModelAttribute("postForm") PostForm postForm,
            BindingResult bindingResult,
            @RequestParam(value = "image", required = false) MultipartFile image,
            RedirectAttributes redirectAttributes,
            Principal principal,
            Model model) {
        try {
            if (bindingResult.hasErrors()) {
                model.addAttribute("categories", Category.values());
                return "posts/new";
            }

            String imagePath = null;
            if (image != null && !image.isEmpty()) {
                // Ensure the MIME type is an image type
                if (!image.getContentType().startsWith("image/")) {
                    bindingResult.rejectValue("imagePath", "image.invalid", "Only image files are allowed.");
                    model.addAttribute("categories", Category.values());
                    return "posts/new";
                }
                try {
                    imagePath = fileStorageService.saveFile(image);
                } catch (Exception e) {
                    bindingResult.rejectValue("imagePath", "image.upload.error", "Failed to upload image: " + e.getMessage());
                    model.addAttribute("categories", Category.values());
                    return "posts/new";
                }
            }

            Post post = postForm.toEntity();
            post.setAuthorUsername(principal.getName());
            post.setImagePath(imagePath);

            postService.createPost(post);
            redirectAttributes.addFlashAttribute("message", "Post created successfully!");
            return "redirect:/posts";
        } catch (Exception e) {
            // Catch any unexpected exceptions during the entire process
            bindingResult.reject("post.creation.error", "An unexpected error occurred during post creation: " + e.getMessage());
            model.addAttribute("categories", Category.values());
            return "posts/new";
        }
    }

    @GetMapping("/{id}")
    public String showPostDetail(@PathVariable Long id, Model model) {
        Post post = postService.getPostById(id)
                .orElseThrow(() -> new RuntimeException("Post not found with id " + id));
        model.addAttribute("post", post);
        return "posts/show";
    }

    @GetMapping("/{id}/edit")
    @PreAuthorize("hasRole('ADMIN') or @ownership.isOwner(#id, authentication.name)")
    public String showEditForm(@PathVariable Long id, Model model) {
        Post post = postService.getPostById(id)
                .orElseThrow(() -> new RuntimeException("Post not found with id " + id));
        model.addAttribute("postForm", PostForm.fromEntity(post));
        model.addAttribute("categories", Category.values());
        return "posts/edit";
    }

    @PostMapping(path = "/{id}", consumes = "multipart/form-data", produces = "text/html")
    @PreAuthorize("hasRole('ADMIN') or @ownership.isOwner(#id, authentication.name)")
    public String updatePost(
            @PathVariable Long id,
            @Valid @ModelAttribute("postForm") PostForm postForm,
            BindingResult bindingResult,
            @RequestParam(value = "image", required = false) MultipartFile image,
            RedirectAttributes redirectAttributes,
            Authentication authentication,
            Model model) {
        try {
            if (bindingResult.hasErrors()) {
                model.addAttribute("categories", Category.values());
                model.addAttribute("postForm", postForm); // Re-add postForm to retain user input
                return "posts/edit";
            }

            Post existingPost = postService.getPostById(id)
                    .orElseThrow(() -> new RuntimeException("Post not found with id " + id));

            String newImagePath = existingPost.getImagePath();
            if (image != null && !image.isEmpty()) {
                // Ensure the MIME type is an image type
                if (!image.getContentType().startsWith("image/")) {
                    bindingResult.rejectValue("imagePath", "image.invalid", "Only image files are allowed.");
                    model.addAttribute("categories", Category.values());
                    model.addAttribute("postForm", postForm); // Re-add postForm to retain user input
                    return "posts/edit";
                }
                try {
                    if (existingPost.getImagePath() != null && existingPost.getImagePath().startsWith("/uploads/")) {
                        fileStorageService.deleteFile(existingPost.getImagePath());
                    }
                    newImagePath = fileStorageService.saveFile(image);
                } catch (Exception e) {
                    bindingResult.rejectValue("imagePath", "image.upload.error", "Failed to upload image: " + e.getMessage());
                    model.addAttribute("categories", Category.values());
                    model.addAttribute("postForm", postForm); // Re-add postForm to retain user input
                    return "posts/edit";
                }
            }

            Post post = postForm.toEntity();
            post.setImagePath(newImagePath);
            postService.updatePost(id, post);
            redirectAttributes.addFlashAttribute("message", "Post updated successfully!");
            return "redirect:/posts/" + id; // Corrected redirect URL
        } catch (Exception e) {
            bindingResult.reject("post.update.error", "An unexpected error occurred during post update: " + e.getMessage());
            model.addAttribute("categories", Category.values());
            model.addAttribute("postForm", postForm); // Re-add postForm to retain user input
            return "posts/edit";
        }
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("hasRole('ADMIN') or @ownership.isOwner(#id, authentication.name)")
    public String deletePost(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        postService.deletePost(id);
        redirectAttributes.addFlashAttribute("message", "Post deleted successfully!");
        return "redirect:/posts";
    }
}
