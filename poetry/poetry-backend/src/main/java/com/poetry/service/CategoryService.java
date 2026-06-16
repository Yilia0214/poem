package com.poetry.service;

import com.poetry.dto.CategoryDTO;
import com.poetry.entity.Category;
import com.poetry.vo.CategoryVO;

import java.util.List;

public interface CategoryService {
    
    List<Category> getCategoryList();
    
    List<CategoryVO> getCategoryTree();
    
    Category getCategoryDetail(Long id);
    
    void addCategory(CategoryDTO dto);
    
    void updateCategory(CategoryDTO dto);
    
    void deleteCategory(Long id);
}
