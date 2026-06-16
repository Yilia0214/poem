package com.poetry.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.poetry.common.Result;
import com.poetry.security.SecurityUtils;
import com.poetry.service.PoetryService;
import com.poetry.vo.PoetryListVO;
import com.poetry.vo.PoetryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/poetry")
@RequiredArgsConstructor
public class PoetryController {

    private final PoetryService poetryService;

    @GetMapping("/list")
    public Result<IPage<PoetryListVO>> getPoetryList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long dynastyId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long authorId,
            @RequestParam(required = false) String keyword) {
        IPage<PoetryListVO> result = poetryService.getPoetryPage(page, size, dynastyId, categoryId, authorId, keyword);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<PoetryVO> getPoetryDetail(@PathVariable Long id) {
        Long userId = SecurityUtils.getUserId();
        PoetryVO vo = poetryService.getPoetryDetail(id, userId);
        return Result.success(vo);
    }

    @GetMapping("/search")
    public Result<IPage<PoetryListVO>> searchPoetry(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam String keyword) {
        IPage<PoetryListVO> result = poetryService.getPoetryPage(page, size, null, null, null, keyword);
        return Result.success(result);
    }

    @GetMapping("/random")
    public Result<List<PoetryListVO>> getRandomPoetry(
            @RequestParam(defaultValue = "5") Integer count) {
        List<PoetryListVO> list = poetryService.getRandomPoetry(count);
        return Result.success(list);
    }

    @GetMapping("/hot")
    public Result<List<PoetryListVO>> getHotPoetry(
            @RequestParam(defaultValue = "10") Integer count) {
        List<PoetryListVO> list = poetryService.getHotPoetry(count);
        return Result.success(list);
    }

    @PostMapping("/like/{id}")
    public Result<Void> likePoetry(@PathVariable Long id) {
        Long userId = SecurityUtils.getUserId();
        poetryService.likePoetry(id, userId);
        return Result.success("点赞成功", null);
    }

    @DeleteMapping("/unlike/{id}")
    public Result<Void> unlikePoetry(@PathVariable Long id) {
        Long userId = SecurityUtils.getUserId();
        poetryService.unlikePoetry(id, userId);
        return Result.success("取消点赞成功", null);
    }
}
