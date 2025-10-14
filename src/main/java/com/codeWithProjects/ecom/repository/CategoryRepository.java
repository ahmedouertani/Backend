package com.codeWithProjects.ecom.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.codeWithProjects.ecom.entity.Category;

public interface CategoryRepository extends JpaRepository<Category,Long>{

}
