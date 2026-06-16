package com.poetry.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CollectionVO {
    private Long id;
    private Long poetryId;
    private String poetryTitle;
    private String authorName;
    private String dynastyName;
    private String content;
    private Long folderId;
    private String folderName;
    private String note;
    private LocalDateTime createTime;
}
