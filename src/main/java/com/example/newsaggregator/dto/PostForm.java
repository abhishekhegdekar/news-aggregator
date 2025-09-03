package com.example.newsaggregator.dto;

import com.example.newsaggregator.model.Category;
import com.example.newsaggregator.model.Post;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.URL;

@Getter
@Setter
public class PostForm {
    private Long id;

    @NotBlank(message = "Title cannot be empty")
    @Size(min = 1, max = 200, message = "Title must be between 1 and 200 characters")
    private String title;

    @NotBlank(message = "Content cannot be empty")
    @Size(min = 1, max = 4000, message = "Content must be between 1 and 4000 characters")
    private String content;

    @URL(message = "Must be a valid URL")
    private String sourceUrl;

    private String imagePath;

    @NotNull(message = "Category cannot be empty")
    private Category category;

    public Post toEntity() {
        Post post = new Post();
        post.setId(this.id);
        post.setTitle(this.title);
        post.setContent(this.content);
        post.setSourceUrl(this.sourceUrl);
        post.setImagePath(this.imagePath);
        post.setCategory(this.category);
        return post;
    }

    public static PostForm fromEntity(Post post) {
        PostForm form = new PostForm();
        form.setId(post.getId());
        form.setTitle(post.getTitle());
        form.setContent(post.getContent());
        form.setSourceUrl(post.getSourceUrl());
        form.setImagePath(post.getImagePath());
        form.setCategory(post.getCategory());
        return form;
    }
}
