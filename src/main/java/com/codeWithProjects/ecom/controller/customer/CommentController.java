package com.codeWithProjects.ecom.controller.customer;

import com.codeWithProjects.ecom.entity.Comment;
import com.codeWithProjects.ecom.entity.User;
import com.codeWithProjects.ecom.repository.UserRepository;
import com.codeWithProjects.ecom.repository.PostRepository;
import com.codeWithProjects.ecom.services.admin.posts.CommentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/comments")
@CrossOrigin(origins = "*")
public class CommentController {

    private final CommentService commentService;
    private final UserRepository userRepository;
    private final PostRepository postRepository;

    public CommentController(CommentService commentService, UserRepository userRepository, PostRepository postRepository) {
        this.commentService = commentService;
        this.userRepository = userRepository;
        this.postRepository = postRepository;
    }


    @GetMapping("/post/{postId}")
    public ResponseEntity<List<Map<String, Object>>> getComments(@PathVariable Long postId) {
        List<Comment> comments = commentService.getCommentsByPostId(postId);

        List<Map<String, Object>> response = comments.stream()
                .map(comment -> Map.<String, Object>of(
                        "id", comment.getId(),
                        "content", comment.getContent(),
                        "createdAt", comment.getCreatedAt() != null ? comment.getCreatedAt().toString() : null,
                        "author", Map.of(
                                "id", comment.getAuthor() != null ? comment.getAuthor().getId() : null,
                                "username", comment.getAuthor() != null ? comment.getAuthor().getNom() : "Anonymous"
                        )
                ))
                .collect(Collectors.toList());  // ✅ use collect(Collectors.toList())

        return ResponseEntity.ok(response);
    }


    @PostMapping
    public ResponseEntity<?> addComment(@RequestBody Map<String, Object> body, Principal principal) {
        if (principal == null)
            return ResponseEntity.status(401).body("Unauthorized");

        String username = principal.getName();
        User user = userRepository.findByEmail(username);
        if (user == null)
            return ResponseEntity.status(401).body("User not found");

        if (body.get("postId") == null || body.get("content") == null)
            return ResponseEntity.badRequest().body("postId and content are required");

        Long postId = Long.valueOf(body.get("postId").toString());
        String content = body.get("content").toString();

        var post = postRepository.findById(postId).orElse(null);
        if (post == null)
            return ResponseEntity.badRequest().body("Post not found");

        Comment comment = new Comment();
        comment.setPost(post);
        comment.setAuthor(user);
        comment.setContent(content);

        commentService.saveComment(comment);

        return ResponseEntity.ok(comment);
    }

}
