package com.poetry.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.poetry.dto.StudyDTO;
import com.poetry.vo.StudyRecordVO;
import com.poetry.vo.StudyStatisticsVO;

public interface StudyService {
    
    void recordStudy(Long userId, StudyDTO dto);
    
    IPage<StudyRecordVO> getStudyRecordPage(Long userId, Integer studyStatus, Integer page, Integer size);
    
    StudyStatisticsVO getStudyStatistics(Long userId);
    
    void updateStudyStatus(Long userId, Long poetryId, Integer studyStatus);
    
    Integer getStudyStatus(Long userId, Long poetryId);
}
