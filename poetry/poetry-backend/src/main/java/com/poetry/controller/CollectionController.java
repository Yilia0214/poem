package com.poetry.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.poetry.common.Result;
import com.poetry.dto.BatchCollectionDTO;
import com.poetry.dto.CollectionDTO;
import com.poetry.dto.FolderDTO;
import com.poetry.entity.Folder;
import com.poetry.security.SecurityUtils;
import com.poetry.service.CollectionService;
import com.poetry.vo.CollectionVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/collection")
@RequiredArgsConstructor
public class CollectionController {

    private final CollectionService collectionService;

    @PostMapping("/add")
    public Result<Void> addCollection(@Valid @RequestBody CollectionDTO dto) {
        Long userId = SecurityUtils.getUserId();
        collectionService.addCollection(userId, dto);
        return Result.success("收藏成功", null);
    }

    @DeleteMapping("/remove/{poetryId}")
    public Result<Void> removeCollection(@PathVariable Long poetryId) {
        Long userId = SecurityUtils.getUserId();
        collectionService.removeCollection(userId, poetryId);
        return Result.success("取消收藏成功", null);
    }

    @GetMapping("/list")
    public Result<IPage<CollectionVO>> getCollectionList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long folderId) {
        Long userId = SecurityUtils.getUserId();
        IPage<CollectionVO> result = collectionService.getCollectionPage(userId, folderId, page, size);
        return Result.success(result);
    }

    @GetMapping("/folder/list")
    public Result<List<Folder>> getFolderList() {
        Long userId = SecurityUtils.getUserId();
        List<Folder> list = collectionService.getFolderList(userId);
        return Result.success(list);
    }

    @PostMapping("/folder/add")
    public Result<Void> addFolder(@Valid @RequestBody FolderDTO dto) {
        Long userId = SecurityUtils.getUserId();
        collectionService.addFolder(userId, dto);
        return Result.success("创建成功", null);
    }

    @PutMapping("/folder/update")
    public Result<Void> updateFolder(@Valid @RequestBody FolderDTO dto) {
        Long userId = SecurityUtils.getUserId();
        collectionService.updateFolder(userId, dto);
        return Result.success("更新成功", null);
    }

    @DeleteMapping("/folder/delete/{id}")
    public Result<Void> deleteFolder(@PathVariable Long id) {
        Long userId = SecurityUtils.getUserId();
        collectionService.deleteFolder(userId, id);
        return Result.success("删除成功", null);
    }

    @PostMapping("/batch/remove")
    public Result<Void> batchRemoveCollections(@Valid @RequestBody BatchCollectionDTO dto) {
        Long userId = SecurityUtils.getUserId();
        collectionService.batchRemoveCollections(userId, dto.getCollectionIds());
        return Result.success("批量取消收藏成功", null);
    }

    @PostMapping("/batch/move")
    public Result<Void> batchMoveCollections(@Valid @RequestBody BatchCollectionDTO dto) {
        Long userId = SecurityUtils.getUserId();
        collectionService.batchMoveCollections(userId, dto.getCollectionIds(), dto.getFolderId());
        return Result.success("批量移动成功", null);
    }
}
