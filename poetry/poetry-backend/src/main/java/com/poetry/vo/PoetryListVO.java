package com.poetry.vo;

import lombok.Data;
import java.util.List;

@Data
public class PoetryListVO {
    private Long id;
    private String title;
    private String authorName;
    private String dynastyName;
    private String categoryName;
    private String content;
    private Integer viewCount;
    private Integer likeCount;
    private Integer collectCount;
    private Integer status;
    private List<TagVO> tags;
}
