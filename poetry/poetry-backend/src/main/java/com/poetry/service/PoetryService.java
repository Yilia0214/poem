package com.poetry.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.poetry.dto.PoetryDTO;
import com.poetry.vo.PoetryListVO;
import com.poetry.vo.PoetryVO;

import java.util.List;

public interface PoetryService {
    
    IPage<PoetryListVO> getPoetryPage(Integer page, Integer size, Long dynastyId, 
        Long categoryId, Long authorId, String keyword);
    
    PoetryVO getPoetryDetail(Long id, Long userId);
    
    List<PoetryListVO> getRandomPoetry(Integer count);
    
    List<PoetryListVO> getHotPoetry(Integer count);
    
    void likePoetry(Long poetryId, Long userId);
    
    void unlikePoetry(Long poetryId, Long userId);
    
    void addPoetry(PoetryDTO dto);
    
    void updatePoetry(PoetryDTO dto);
    
    void deletePoetry(Long id);
    
    IPage<PoetryListVO> getAdminPoetryPage(Integer page, Integer size, Long dynastyId, 
        Long categoryId, Long authorId, Integer status, String keyword);
    
    void updatePoetryStatus(Long id, Integer status);
    
    void batchDeletePoetry(Long[] ids);
}
