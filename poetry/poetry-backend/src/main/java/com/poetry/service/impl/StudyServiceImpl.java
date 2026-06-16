package com.poetry.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poetry.common.Constants;
import com.poetry.dto.StudyDTO;
import com.poetry.entity.StudyRecord;
import com.poetry.exception.BusinessException;
import com.poetry.mapper.StudyRecordMapper;
import com.poetry.service.StudyService;
import com.poetry.vo.StudyRecordVO;
import com.poetry.vo.StudyStatisticsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class StudyServiceImpl implements StudyService {

    private final StudyRecordMapper studyRecordMapper;

    @Override
    public void recordStudy(Long userId, StudyDTO dto) {
        StudyRecord record = studyRecordMapper.selectOne(new LambdaQueryWrapper<StudyRecord>()
            .eq(StudyRecord::getUserId, userId)
            .eq(StudyRecord::getPoetryId, dto.getPoetryId()));
        
        if (record == null) {
            record = new StudyRecord();
            record.setUserId(userId);
            record.setPoetryId(dto.getPoetryId());
            record.setStudyStatus(dto.getStudyStatus() != null ? dto.getStudyStatus() : Constants.STUDY_STATUS_LEARNING);
            record.setStudyCount(1);
            record.setLastStudyTime(LocalDateTime.now());
            studyRecordMapper.insert(record);
        } else {
            record.setStudyCount(record.getStudyCount() + 1);
            record.setLastStudyTime(LocalDateTime.now());
            if (dto.getStudyStatus() != null) {
                record.setStudyStatus(dto.getStudyStatus());
            }
            studyRecordMapper.updateById(record);
        }
    }

    @Override
    public IPage<StudyRecordVO> getStudyRecordPage(Long userId, Integer studyStatus, Integer page, Integer size) {
        Page<StudyRecordVO> pageParam = new Page<>(page, size);
        return studyRecordMapper.selectStudyRecordPage(pageParam, userId, studyStatus);
    }

    @Override
    public StudyStatisticsVO getStudyStatistics(Long userId) {
        StudyStatisticsVO vo = studyRecordMapper.selectStudyStatistics(userId);
        if (vo == null) {
            vo = new StudyStatisticsVO();
            vo.setTotalCount(0);
            vo.setNotStartedCount(0);
            vo.setLearningCount(0);
            vo.setMasteredCount(0);
            vo.setTotalStudyCount(0);
        }
        return vo;
    }

    @Override
    public void updateStudyStatus(Long userId, Long poetryId, Integer studyStatus) {
        StudyRecord record = studyRecordMapper.selectOne(new LambdaQueryWrapper<StudyRecord>()
            .eq(StudyRecord::getUserId, userId)
            .eq(StudyRecord::getPoetryId, poetryId));
        
        if (record == null) {
            throw new BusinessException("学习记录不存在");
        }
        
        record.setStudyStatus(studyStatus);
        studyRecordMapper.updateById(record);
    }

    @Override
    public Integer getStudyStatus(Long userId, Long poetryId) {
        StudyRecord record = studyRecordMapper.selectOne(new LambdaQueryWrapper<StudyRecord>()
            .eq(StudyRecord::getUserId, userId)
            .eq(StudyRecord::getPoetryId, poetryId));
        
        return record != null ? record.getStudyStatus() : null;
    }
}
