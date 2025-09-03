package com.example.newsaggregator;

import com.example.newsaggregator.model.Post;
import com.example.newsaggregator.repository.PostRepository;
import com.example.newsaggregator.security.OwnershipEvaluator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class OwnershipEvaluatorTests {

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private OwnershipEvaluator ownershipEvaluator;

    private Post testPost;

    @BeforeEach
    void setUp() {
        testPost = new Post();
        testPost.setId(1L);
        testPost.setAuthorUsername("testuser");
    }

    @Test
    void isOwner_shouldReturnTrue_whenUserIsAuthor() {
        when(postRepository.findById(1L)).thenReturn(Optional.of(testPost));
        assertTrue(ownershipEvaluator.isOwner(1L, "testuser"));
    }

    @Test
    void isOwner_shouldReturnFalse_whenUserIsNotAuthor() {
        when(postRepository.findById(1L)).thenReturn(Optional.of(testPost));
        assertFalse(ownershipEvaluator.isOwner(1L, "anotheruser"));
    }

    @Test
    void isOwner_shouldReturnFalse_whenPostDoesNotExist() {
        when(postRepository.findById(2L)).thenReturn(Optional.empty());
        assertFalse(ownershipEvaluator.isOwner(2L, "testuser"));
    }

    @Test
    void isOwner_shouldReturnFalse_whenPostIdIsNull() {
        assertFalse(ownershipEvaluator.isOwner(null, "testuser"));
    }

    @Test
    void isOwner_shouldReturnFalse_whenUsernameIsNull() {
        assertFalse(ownershipEvaluator.isOwner(1L, null));
    }
}
