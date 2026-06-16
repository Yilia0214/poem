package com.poetry.controller;

import com.poetry.common.Result;
import com.poetry.entity.Dynasty;
import com.poetry.service.DynastyService;
import com.poetry.vo.AuthorVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dynasty")
@RequiredArgsConstructor
public class DynastyController {

    private final DynastyService dynastyService;

    @GetMapping("/list")
    public Result<List<Dynasty>> getDynastyList() {
        List<Dynasty> list = dynastyService.getDynastyList();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Dynasty> getDynastyDetail(@PathVariable Long id) {
        Dynasty dynasty = dynastyService.getDynastyDetail(id);
        return Result.success(dynasty);
    }

    @GetMapping("/{id}/authors")
    public Result<List<AuthorVO>> getDynastyAuthors(@PathVariable Long id) {
        List<AuthorVO> list = dynastyService.getDynastyAuthors(id);
        return Result.success(list);
    }
}
