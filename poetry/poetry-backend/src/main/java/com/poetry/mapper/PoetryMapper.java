package com.poetry.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poetry.entity.Poetry;
import com.poetry.vo.PoetryListVO;
import com.poetry.vo.PoetryVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PoetryMapper extends BaseMapper<Poetry> {
    
    IPage<PoetryListVO> selectPoetryPage(Page<PoetryListVO> page, 
        @Param("dynastyId") Long dynastyId, 
        @Param("categoryId") Long categoryId,
        @Param("authorId") Long authorId,
        @Param("keyword") String keyword);
    
    IPage<PoetryListVO> selectAdminPoetryPage(Page<PoetryListVO> page,
        @Param("dynastyId") Long dynastyId,
        @Param("categoryId") Long categoryId,
        @Param("authorId") Long authorId,
        @Param("status") Integer status,
        @Param("keyword") String keyword);
    
    PoetryVO selectPoetryDetail(@Param("id") Long id);
    
    List<PoetryListVO> selectRandomPoetry(@Param("count") Integer count);
    
    List<PoetryListVO> selectHotPoetry(@Param("count") Integer count);
}
