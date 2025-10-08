package com.codeWithProjects.ecom.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.codeWithProjects.ecom.entity.Newsletter;

public interface NewsletterRepository extends JpaRepository<Newsletter, Long> {
    boolean existsByEmail(String email);
}