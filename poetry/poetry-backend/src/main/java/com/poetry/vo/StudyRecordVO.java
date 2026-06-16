package com.poetry.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class StudyRecordVO {
    private Long id;
    private Long poetryId;
    private String poetryTitle;
    private String authorName;
    private String dynastyName;
    private Integer studyStatus;
    private Integer studyCount;
    private LocalDateTime lastStudyTime;
    private LocalDateTime createTime;
}
