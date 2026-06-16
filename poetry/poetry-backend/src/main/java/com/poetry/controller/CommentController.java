package com.poetry.controller;

import com.poetry.common.Result;
import com.poetry.dto.CommentDTO;
import com.poetry.security.SecurityUtils;
import com.poetry.service.CommentService;
import com.poetry.vo.CommentVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comment")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @GetMapping("/list/{poetryId}")
    public Result<List<CommentVO>> getCommentList(@PathVariable Long poetryId) {
        Long userId = SecurityUtils.getUserId();
        List<CommentVO> list = commentService.getCommentsByPoetryId(poetryId, userId);
        return Result.success(list);
    }

    @PostMapping("/add")
    public Result<Void> addComment(@Valid @RequestBody CommentDTO dto) {
        Long userId = SecurityUtils.getUserId();
        commentService.addComment(userId, dto);
        return Result.success("评论成功", null);
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteComment(@PathVariable Long id) {
        Long userId = SecurityUtils.getUserId();
        commentService.deleteComment(userId, id);
        return Result.success("删除成功", null);
    }

    @PostMapping("/like/{id}")
    public Result<Void> likeComment(@PathVariable Long id) {
        Long userId = SecurityUtils.getUserId();
        commentService.likeComment(userId, id);
        return Result.success("点赞成功", null);
    }

    @DeleteMapping("/unlike/{id}")
    public Result<Void> unlikeComment(@PathVariable Long id) {
        Long userId = SecurityUtils.getUserId();
        commentService.unlikeComment(userId, id);
        return Result.success("取消点赞成功", null);
    }
}
