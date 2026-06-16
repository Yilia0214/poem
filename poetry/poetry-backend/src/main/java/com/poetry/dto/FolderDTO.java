package com.poetry.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class FolderDTO {
    private Long id;
    @NotBlank(message = "收藏夹名称不能为空")
    private String name;
    private String description;
    private Integer isPublic;
}
