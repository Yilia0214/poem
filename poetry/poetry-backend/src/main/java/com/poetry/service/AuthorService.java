package com.poetry.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.poetry.dto.AuthorDTO;
import com.poetry.vo.AuthorVO;
import com.poetry.vo.PoetryListVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AuthorService {
    
    IPage<AuthorVO> getAuthorPage(Integer page, Integer size, Long dynastyId, String keyword);
    
    AuthorVO getAuthorDetail(Long id);
    
    IPage<PoetryListVO> getAuthorPoems(Long authorId, Integer page, Integer size);
    
    List<AuthorVO> getFamousAuthors(Integer count);
    
    void addAuthor(AuthorDTO dto);
    
    void updateAuthor(AuthorDTO dto);
    
    void deleteAuthor(Long id);
    
    String uploadPortrait(Long authorId, MultipartFile file);
    
    void batchDeleteAuthor(Long[] ids);
}
