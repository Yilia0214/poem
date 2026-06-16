package com.poetry.vo;

import lombok.Data;

@Data
public class StudyStatisticsVO {
    private Integer totalCount;
    private Integer notStartedCount;
    private Integer learningCount;
    private Integer masteredCount;
    private Integer totalStudyCount;
}
