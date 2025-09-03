package com.example.newsaggregator.security;

import com.example.newsaggregator.model.Post;
import com.example.newsaggregator.repository.PostRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component("ownership")
public class OwnershipEvaluator {

    private final PostRepository postRepository;

    public OwnershipEvaluator(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    public boolean isOwner(Long postId, String username) {
        if (postId == null || username == null) {
            return false;
        }
        Optional<Post> postOptional = postRepository.findById(postId);
        return postOptional.map(post -> post.getAuthorUsername().equals(username)).orElse(false);
    }
}
