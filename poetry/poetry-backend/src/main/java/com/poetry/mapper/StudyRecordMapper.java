package com.poetry.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poetry.entity.StudyRecord;
import com.poetry.vo.StudyRecordVO;
import com.poetry.vo.StudyStatisticsVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface StudyRecordMapper extends BaseMapper<StudyRecord> {
    
    IPage<StudyRecordVO> selectStudyRecordPage(Page<StudyRecordVO> page, 
        @Param("userId") Long userId,
        @Param("studyStatus") Integer studyStatus);
    
    StudyStatisticsVO selectStudyStatistics(@Param("userId") Long userId);
}
