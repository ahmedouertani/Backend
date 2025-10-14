package com.codeWithProjects.ecom.services.admin.posts;

import com.codeWithProjects.ecom.dto.PostDTO;
import com.codeWithProjects.ecom.entity.Post;
import com.codeWithProjects.ecom.repository.CommentRepository;
import com.codeWithProjects.ecom.repository.PostRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Base64;
import java.util.List;
import java.util.Optional;

@Service
public class PostsService {
    private final CommentRepository commentRepository;

    private final PostRepository postRepository;

    public PostsService(PostRepository postRepository,CommentRepository commentRepository) {
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
    }

    public Post savePost(Post post) {
        post.setCreatedAt(java.time.LocalDateTime.now());
        return postRepository.save(post);
    }

    public List<PostDTO> getAllPosts() {
        return postRepository.findAll().stream().map(this::mapToDTO).toList();
    }

    public Optional<PostDTO> getPostById(Long id) {
        return postRepository.findById(id).map(this::mapToDTO);
    }
    @Transactional
    public void deletePost(Long id) {
        commentRepository.deleteByPostId(id); // delete related comments
        postRepository.deleteById(id);
    }

    // 🔥 Mapper method
    private PostDTO mapToDTO(Post post) {
        PostDTO dto = new PostDTO();
        dto.setId(post.getId());
        dto.setTitle(post.getTitle());
        dto.setDescription(post.getDescription());
        dto.setCreatedAt(post.getCreatedAt());

        if (post.getImage() != null) {
            dto.setImageBase64(Base64.getEncoder().encodeToString(post.getImage()));
        }

        if (post.getAuthor() != null) {
            dto.setAuthorName(post.getAuthor().getNom());
        }

        return dto;
    }
}
