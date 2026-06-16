package com.poetry.controller.admin;

import com.poetry.common.Result;
import com.poetry.dto.TagDTO;
import com.poetry.entity.Tag;
import com.poetry.service.TagService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/tag")
@RequiredArgsConstructor
public class AdminTagController {

    private final TagService tagService;

    @GetMapping("/list")
    public Result<List<Tag>> getTagList() {
        List<Tag> list = tagService.getTagList();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Tag> getTagDetail(@PathVariable Long id) {
        Tag tag = tagService.getTagDetail(id);
        return Result.success(tag);
    }

    @PostMapping("/add")
    public Result<Void> addTag(@Valid @RequestBody TagDTO dto) {
        tagService.addTag(dto);
        return Result.success("添加成功", null);
    }

    @PutMapping("/update")
    public Result<Void> updateTag(@Valid @RequestBody TagDTO dto) {
        tagService.updateTag(dto);
        return Result.success("更新成功", null);
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteTag(@PathVariable Long id) {
        tagService.deleteTag(id);
        return Result.success("删除成功", null);
    }
}
