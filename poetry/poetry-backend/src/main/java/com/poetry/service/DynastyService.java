package com.poetry.service;

import com.poetry.dto.DynastyDTO;
import com.poetry.entity.Dynasty;
import com.poetry.vo.AuthorVO;

import java.util.List;

public interface DynastyService {
    
    List<Dynasty> getDynastyList();
    
    Dynasty getDynastyDetail(Long id);
    
    List<AuthorVO> getDynastyAuthors(Long dynastyId);
    
    void addDynasty(DynastyDTO dto);
    
    void updateDynasty(DynastyDTO dto);
    
    void deleteDynasty(Long id);
}
