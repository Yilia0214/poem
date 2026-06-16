package com.poetry.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.poetry.common.Result;
import com.poetry.service.AuthorService;
import com.poetry.vo.AuthorVO;
import com.poetry.vo.PoetryListVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/author")
@RequiredArgsConstructor
public class AuthorController {

    private final AuthorService authorService;

    @GetMapping("/list")
    public Result<IPage<AuthorVO>> getAuthorList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long dynastyId,
            @RequestParam(required = false) String keyword) {
        IPage<AuthorVO> result = authorService.getAuthorPage(page, size, dynastyId, keyword);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<AuthorVO> getAuthorDetail(@PathVariable Long id) {
        AuthorVO vo = authorService.getAuthorDetail(id);
        return Result.success(vo);
    }

    @GetMapping("/{id}/poems")
    public Result<IPage<PoetryListVO>> getAuthorPoems(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        IPage<PoetryListVO> result = authorService.getAuthorPoems(id, page, size);
        return Result.success(result);
    }

    @GetMapping("/famous")
    public Result<List<AuthorVO>> getFamousAuthors(
            @RequestParam(defaultValue = "10") Integer count) {
        List<AuthorVO> list = authorService.getFamousAuthors(count);
        return Result.success(list);
    }
}
