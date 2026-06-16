package com.poetry.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.poetry.dto.CommentDTO;
import com.poetry.vo.CommentVO;

import java.util.List;

public interface CommentService {
    
    List<CommentVO> getCommentsByPoetryId(Long poetryId, Long userId);
    
    void addComment(Long userId, CommentDTO dto);
    
    void deleteComment(Long userId, Long commentId);
    
    void likeComment(Long userId, Long commentId);
    
    void unlikeComment(Long userId, Long commentId);
    
    IPage<CommentVO> getAdminCommentPage(Integer page, Integer size, Long poetryId, Long userId, String keyword);
    
    void adminDeleteComment(Long commentId);
    
    void batchDeleteComment(Long[] ids);
    
    void updateCommentStatus(Long commentId, Integer status);
}
