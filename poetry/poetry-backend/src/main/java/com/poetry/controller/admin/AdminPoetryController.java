package com.poetry.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.poetry.common.Result;
import com.poetry.dto.PoetryDTO;
import com.poetry.service.PoetryService;
import com.poetry.vo.PoetryListVO;
import com.poetry.vo.PoetryVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/poetry")
@RequiredArgsConstructor
public class AdminPoetryController {

    private final PoetryService poetryService;

    @GetMapping("/list")
    public Result<IPage<PoetryListVO>> getPoetryList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long dynastyId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long authorId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        IPage<PoetryListVO> result = poetryService.getAdminPoetryPage(page, size, dynastyId, categoryId, authorId, status, keyword);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<PoetryVO> getPoetryDetail(@PathVariable Long id) {
        PoetryVO vo = poetryService.getPoetryDetail(id, null);
        return Result.success(vo);
    }

    @PostMapping("/add")
    public Result<Void> addPoetry(@Valid @RequestBody PoetryDTO dto) {
        poetryService.addPoetry(dto);
        return Result.success("添加成功", null);
    }

    @PutMapping("/update")
    public Result<Void> updatePoetry(@Valid @RequestBody PoetryDTO dto) {
        poetryService.updatePoetry(dto);
        return Result.success("更新成功", null);
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deletePoetry(@PathVariable Long id) {
        poetryService.deletePoetry(id);
        return Result.success("删除成功", null);
    }

    @PutMapping("/status/{id}")
    public Result<Void> updatePoetryStatus(
            @PathVariable Long id,
            @RequestParam Integer status) {
        poetryService.updatePoetryStatus(id, status);
        return Result.success("更新成功", null);
    }

    @PostMapping("/batch/delete")
    public Result<Void> batchDeletePoetry(@RequestBody Long[] ids) {
        poetryService.batchDeletePoetry(ids);
        return Result.success("批量删除成功", null);
    }
}
