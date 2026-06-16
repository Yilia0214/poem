package com.poetry.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poetry.entity.Comment;
import com.poetry.vo.CommentVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
    
    List<CommentVO> selectCommentsByPoetryId(@Param("poetryId") Long poetryId);
    
    IPage<CommentVO> selectCommentPage(Page<CommentVO> page, 
        @Param("poetryId") Long poetryId,
        @Param("keyword") String keyword);
    
    IPage<CommentVO> selectAdminCommentPage(Page<CommentVO> page,
        @Param("poetryId") Long poetryId,
        @Param("userId") Long userId,
        @Param("keyword") String keyword);
}
