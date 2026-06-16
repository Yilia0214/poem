package com.poetry.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.poetry.common.Result;
import com.poetry.dto.StudyDTO;
import com.poetry.security.SecurityUtils;
import com.poetry.service.StudyService;
import com.poetry.vo.StudyRecordVO;
import com.poetry.vo.StudyStatisticsVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/study")
@RequiredArgsConstructor
public class StudyController {

    private final StudyService studyService;

    @PostMapping("/record")
    public Result<Void> recordStudy(@Valid @RequestBody StudyDTO dto) {
        Long userId = SecurityUtils.getUserId();
        studyService.recordStudy(userId, dto);
        return Result.success("记录成功", null);
    }

    @GetMapping("/list")
    public Result<IPage<StudyRecordVO>> getStudyRecordList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer studyStatus) {
        Long userId = SecurityUtils.getUserId();
        IPage<StudyRecordVO> result = studyService.getStudyRecordPage(userId, studyStatus, page, size);
        return Result.success(result);
    }

    @GetMapping("/statistics")
    public Result<StudyStatisticsVO> getStudyStatistics() {
        Long userId = SecurityUtils.getUserId();
        StudyStatisticsVO vo = studyService.getStudyStatistics(userId);
        return Result.success(vo);
    }

    @PutMapping("/status/{poetryId}")
    public Result<Void> updateStudyStatus(
            @PathVariable Long poetryId,
            @RequestParam Integer studyStatus) {
        Long userId = SecurityUtils.getUserId();
        studyService.updateStudyStatus(userId, poetryId, studyStatus);
        return Result.success("更新成功", null);
    }

    @GetMapping("/status/{poetryId}")
    public Result<Integer> getStudyStatus(@PathVariable Long poetryId) {
        Long userId = SecurityUtils.getUserId();
        Integer status = studyService.getStudyStatus(userId, poetryId);
        return Result.success(status);
    }
}
