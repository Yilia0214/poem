package com.poetry.vo;

import lombok.Data;
import java.util.List;

@Data
public class CategoryVO {
    private Long id;
    private String name;
    private Long parentId;
    private String description;
    private Integer sortOrder;
    private List<CategoryVO> children;
}
