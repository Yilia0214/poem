package com.poetry.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poetry.common.Constants;
import com.poetry.dto.CommentDTO;
import com.poetry.entity.Comment;
import com.poetry.entity.Like;
import com.poetry.exception.BusinessException;
import com.poetry.mapper.CommentMapper;
import com.poetry.mapper.LikeMapper;
import com.poetry.service.CommentService;
import com.poetry.vo.CommentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;
    private final LikeMapper likeMapper;

    @Override
    public List<CommentVO> getCommentsByPoetryId(Long poetryId, Long userId) {
        List<CommentVO> allComments = commentMapper.selectCommentsByPoetryId(poetryId);
        
        // 设置是否点赞
        if (userId != null) {
            List<Long> likedIds = likeMapper.selectList(new LambdaQueryWrapper<Like>()
                .eq(Like::getUserId, userId)
                .eq(Like::getTargetType, Constants.LIKE_TARGET_COMMENT))
                .stream().map(Like::getTargetId).collect(Collectors.toList());
            allComments.forEach(c -> c.setIsLiked(likedIds.contains(c.getId())));
        } else {
            allComments.forEach(c -> c.setIsLiked(false));
        }
        
        // 构建树形结构
        Map<Long, List<CommentVO>> childrenMap = allComments.stream()
            .filter(c -> c.getParentId() != null && c.getParentId() > 0)
            .collect(Collectors.groupingBy(CommentVO::getParentId));
        
        List<CommentVO> rootComments = allComments.stream()
            .filter(c -> c.getParentId() == null || c.getParentId() == 0)
            .collect(Collectors.toList());
        
        rootComments.forEach(root -> root.setReplies(childrenMap.getOrDefault(root.getId(), new ArrayList<>())));
        
        return rootComments;
    }

    @Override
    public void addComment(Long userId, CommentDTO dto) {
        Comment comment = new Comment();
        comment.setPoetryId(dto.getPoetryId());
        comment.setUserId(userId);
        comment.setParentId(dto.getParentId() != null ? dto.getParentId() : 0L);
        comment.setReplyUserId(dto.getReplyUserId());
        comment.setContent(dto.getContent());
        comment.setLikeCount(0);
        comment.setStatus(Constants.COMMENT_STATUS_NORMAL);
        commentMapper.insert(comment);
    }

    @Override
    public void deleteComment(Long userId, Long commentId) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new BusinessException("评论不存在");
        }
        if (!comment.getUserId().equals(userId)) {
            throw new BusinessException("无权删除该评论");
        }
        comment.setStatus(Constants.COMMENT_STATUS_DELETED);
        commentMapper.updateById(comment);
    }

    @Override
    @Transactional
    public void likeComment(Long userId, Long commentId) {
        Like exist = likeMapper.selectOne(new LambdaQueryWrapper<Like>()
            .eq(Like::getUserId, userId)
            .eq(Like::getTargetId, commentId)
            .eq(Like::getTargetType, Constants.LIKE_TARGET_COMMENT));
        if (exist != null) {
            throw new BusinessException("已经点赞过了");
        }
        
        Like like = new Like();
        like.setUserId(userId);
        like.setTargetId(commentId);
        like.setTargetType(Constants.LIKE_TARGET_COMMENT);
        likeMapper.insert(like);
        
        Comment comment = commentMapper.selectById(commentId);
        if (comment != null) {
            comment.setLikeCount(comment.getLikeCount() + 1);
            commentMapper.updateById(comment);
        }
    }

    @Override
    @Transactional
    public void unlikeComment(Long userId, Long commentId) {
        int deleted = likeMapper.delete(new LambdaQueryWrapper<Like>()
            .eq(Like::getUserId, userId)
            .eq(Like::getTargetId, commentId)
            .eq(Like::getTargetType, Constants.LIKE_TARGET_COMMENT));
        
        if (deleted > 0) {
            Comment comment = commentMapper.selectById(commentId);
            if (comment != null) {
                comment.setLikeCount(Math.max(0, comment.getLikeCount() - 1));
                commentMapper.updateById(comment);
            }
        }
    }

    @Override
    public IPage<CommentVO> getAdminCommentPage(Integer page, Integer size, Long poetryId, Long userId, String keyword) {
        Page<CommentVO> pageParam = new Page<>(page, size);
        return commentMapper.selectAdminCommentPage(pageParam, poetryId, userId, keyword);
    }

    @Override
    public void adminDeleteComment(Long commentId) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment != null) {
            comment.setStatus(Constants.COMMENT_STATUS_DELETED);
            commentMapper.updateById(comment);
        }
    }

    @Override
    public void batchDeleteComment(Long[] ids) {
        for (Long id : ids) {
            adminDeleteComment(id);
        }
    }

    @Override
    public void updateCommentStatus(Long commentId, Integer status) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new BusinessException("评论不存在");
        }
        comment.setStatus(status);
        commentMapper.updateById(comment);
    }
}
