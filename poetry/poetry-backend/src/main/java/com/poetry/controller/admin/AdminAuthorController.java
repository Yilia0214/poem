package com.poetry.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.poetry.common.Result;
import com.poetry.dto.AuthorDTO;
import com.poetry.service.AuthorService;
import com.poetry.vo.AuthorVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin/author")
@RequiredArgsConstructor
public class AdminAuthorController {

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

    @PostMapping("/add")
    public Result<Void> addAuthor(@Valid @RequestBody AuthorDTO dto) {
        authorService.addAuthor(dto);
        return Result.success("添加成功", null);
    }

    @PutMapping("/update")
    public Result<Void> updateAuthor(@Valid @RequestBody AuthorDTO dto) {
        authorService.updateAuthor(dto);
        return Result.success("更新成功", null);
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteAuthor(@PathVariable Long id) {
        authorService.deleteAuthor(id);
        return Result.success("删除成功", null);
    }

    @PostMapping("/portrait/{id}")
    public Result<String> uploadPortrait(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        String portraitUrl = authorService.uploadPortrait(id, file);
        return Result.success("上传成功", portraitUrl);
    }

    @PostMapping("/batch/delete")
    public Result<Void> batchDeleteAuthor(@RequestBody Long[] ids) {
        authorService.batchDeleteAuthor(ids);
        return Result.success("批量删除成功", null);
    }
}
