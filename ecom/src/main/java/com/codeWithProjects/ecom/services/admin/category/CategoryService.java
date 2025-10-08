package com.codeWithProjects.ecom.services.admin.category;

import com.codeWithProjects.ecom.entity.Category;

import java.util.List;

import com.codeWithProjects.ecom.dto.CategoryDto;

public interface CategoryService {
    Category createcategory(CategoryDto categoryDto);
    
     List<Category> getACategories();
     void deleteCategory(Long id); 
}
