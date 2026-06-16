package com.poetry.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.List;

@Data
public class PoetryDTO {
    private Long id;
    @NotBlank(message = "标题不能为空")
    private String title;
    private Long authorId;
    private Long dynastyId;
    private Long categoryId;
    @NotBlank(message = "内容不能为空")
    private String content;
    private String translation;
    private String annotation;
    private String appreciation;
    private String background;
    private String audioUrl;
    private Integer status;
    private List<Long> tagIds;
}
