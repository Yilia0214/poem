package com.poetry.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poetry.dto.CategoryDTO;
import com.poetry.entity.Category;
import com.poetry.entity.Poetry;
import com.poetry.exception.BusinessException;
import com.poetry.mapper.CategoryMapper;
import com.poetry.mapper.PoetryMapper;
import com.poetry.service.CategoryService;
import com.poetry.vo.CategoryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;
    private final PoetryMapper poetryMapper;

    @Override
    public List<Category> getCategoryList() {
        return categoryMapper.selectList(
            new LambdaQueryWrapper<Category>().orderByAsc(Category::getSortOrder));
    }

    @Override
    public List<CategoryVO> getCategoryTree() {
        List<Category> allCategories = getCategoryList();
        List<CategoryVO> voList = allCategories.stream()
            .map(this::toCategoryVO)
            .collect(Collectors.toList());
        
        return buildTree(voList, 0L);
    }

    @Override
    public Category getCategoryDetail(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        return category;
    }

    @Override
    public void addCategory(CategoryDTO dto) {
        Category category = new Category();
        BeanUtil.copyProperties(dto, category);
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        categoryMapper.insert(category);
    }

    @Override
    public void updateCategory(CategoryDTO dto) {
        Category category = categoryMapper.selectById(dto.getId());
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        BeanUtil.copyProperties(dto, category, "id", "createTime");
        categoryMapper.updateById(category);
    }

    @Override
    public void deleteCategory(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        // 检查是否有子分类
        Long childCount = categoryMapper.selectCount(
            new LambdaQueryWrapper<Category>().eq(Category::getParentId, id));
        if (childCount > 0) {
            throw new BusinessException("该分类下还有子分类，无法删除");
        }
        // 检查是否有关联的诗词
        Long poetryCount = poetryMapper.selectCount(
            new LambdaQueryWrapper<Poetry>().eq(Poetry::getCategoryId, id));
        if (poetryCount > 0) {
            throw new BusinessException("该分类下还有诗词，无法删除");
        }
        categoryMapper.deleteById(id);
    }

    private List<CategoryVO> buildTree(List<CategoryVO> list, Long parentId) {
        List<CategoryVO> result = new ArrayList<>();
        for (CategoryVO vo : list) {
            if (parentId.equals(vo.getParentId())) {
                vo.setChildren(buildTree(list, vo.getId()));
                result.add(vo);
            }
        }
        return result;
    }

    private CategoryVO toCategoryVO(Category category) {
        CategoryVO vo = new CategoryVO();
        BeanUtil.copyProperties(category, vo);
        return vo;
    }
}
