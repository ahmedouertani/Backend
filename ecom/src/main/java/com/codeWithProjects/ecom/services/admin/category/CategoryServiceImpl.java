package com.codeWithProjects.ecom.services.admin.category;



import java.util.List;

import org.springframework.stereotype.Service;

import com.codeWithProjects.ecom.dto.CategoryDto;
import com.codeWithProjects.ecom.entity.Category;
import com.codeWithProjects.ecom.repository.CategoryRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {


        private final CategoryRepository categoryRepository;

        public Category createcategory(CategoryDto categoryDto){

            Category category = new Category();
            category.setName(categoryDto.getName());
            category.setDescription(categoryDto.getDescription());
            category.setIconClass(categoryDto.getIconClass());
            category.setType(categoryDto.getType());

            return categoryRepository.save(category);

        }


        public List<Category> getACategories(){
            return categoryRepository.findAll();
        }
         @Override
        public void deleteCategory(Long id) {
            if (!categoryRepository.existsById(id)) {
                throw new IllegalArgumentException("Category not found with ID: " + id);
            }
            categoryRepository.deleteById(id);
        }
}
