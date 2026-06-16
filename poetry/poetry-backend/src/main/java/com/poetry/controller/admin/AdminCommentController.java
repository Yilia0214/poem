package com.poetry.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.poetry.common.Result;
import com.poetry.service.CommentService;
import com.poetry.vo.CommentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/comment")
@RequiredArgsConstructor
public class AdminCommentController {

    private final CommentService commentService;

    @GetMapping("/list")
    public Result<IPage<CommentVO>> getCommentList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long poetryId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String keyword) {
        IPage<CommentVO> result = commentService.getAdminCommentPage(page, size, poetryId, userId, keyword);
        return Result.success(result);
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteComment(@PathVariable Long id) {
        commentService.adminDeleteComment(id);
        return Result.success("删除成功", null);
    }

    @PostMapping("/batch/delete")
    public Result<Void> batchDeleteComment(@RequestBody Long[] ids) {
        commentService.batchDeleteComment(ids);
        return Result.success("批量删除成功", null);
    }

    @PutMapping("/status/{id}")
    public Result<Void> updateCommentStatus(
            @PathVariable Long id,
            @RequestParam Integer status) {
        commentService.updateCommentStatus(id, status);
        return Result.success("更新成功", null);
    }
}
