package com.poetry.controller;

import com.poetry.common.Result;
import com.poetry.entity.Tag;
import com.poetry.service.TagService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tag")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    @GetMapping("/list")
    public Result<List<Tag>> getTagList() {
        List<Tag> list = tagService.getTagList();
        return Result.success(list);
    }
}
