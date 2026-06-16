package com.poetry.controller.admin;

import com.poetry.common.Result;
import com.poetry.dto.DynastyDTO;
import com.poetry.entity.Dynasty;
import com.poetry.service.DynastyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/dynasty")
@RequiredArgsConstructor
public class AdminDynastyController {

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

    @PostMapping("/add")
    public Result<Void> addDynasty(@Valid @RequestBody DynastyDTO dto) {
        dynastyService.addDynasty(dto);
        return Result.success("添加成功", null);
    }

    @PutMapping("/update")
    public Result<Void> updateDynasty(@Valid @RequestBody DynastyDTO dto) {
        dynastyService.updateDynasty(dto);
        return Result.success("更新成功", null);
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteDynasty(@PathVariable Long id) {
        dynastyService.deleteDynasty(id);
        return Result.success("删除成功", null);
    }
}
