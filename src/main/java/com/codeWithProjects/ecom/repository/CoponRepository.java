package com.codeWithProjects.ecom.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.codeWithProjects.ecom.entity.Copon;

@Repository
public interface CoponRepository extends JpaRepository<Copon,Long>{


    boolean existsByCode(String code);

    Optional<Copon> findByCode(String message);
}