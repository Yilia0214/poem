package com.poetry.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PoetryVO {
    private Long id;
    private String title;
    private Long authorId;
    private String authorName;
    private Long dynastyId;
    private String dynastyName;
    private Long categoryId;
    private String categoryName;
    private String content;
    private String translation;
    private String annotation;
    private String appreciation;
    private String background;
    private String audioUrl;
    private Integer viewCount;
    private Integer likeCount;
    private Integer collectCount;
    private Integer status;
    private LocalDateTime createTime;
    private List<TagVO> tags;
    private Boolean isLiked;
    private Boolean isCollected;
}
