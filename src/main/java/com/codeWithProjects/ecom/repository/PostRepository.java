package com.codeWithProjects.ecom.repository;

import com.codeWithProjects.ecom.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepository extends JpaRepository<Post, Long> {
}
