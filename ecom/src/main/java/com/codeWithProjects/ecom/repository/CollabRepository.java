package com.codeWithProjects.ecom.repository;

import com.codeWithProjects.ecom.entity.Collab;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CollabRepository extends JpaRepository<Collab, Long> {
}
