package com.poetry.service;

import com.poetry.dto.TagDTO;
import com.poetry.entity.Tag;
import com.poetry.vo.TagVO;

import java.util.List;

public interface TagService {
    
    List<Tag> getTagList();
    
    List<TagVO> getTagsByPoetryId(Long poetryId);
    
    Tag getTagDetail(Long id);
    
    void addTag(TagDTO dto);
    
    void updateTag(TagDTO dto);
    
    void deleteTag(Long id);
}
