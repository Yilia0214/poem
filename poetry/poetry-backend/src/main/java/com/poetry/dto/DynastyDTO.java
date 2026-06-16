package com.poetry.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DynastyDTO {
    private Long id;
    @NotBlank(message = "朝代名称不能为空")
    private String name;
    private Integer startYear;
    private Integer endYear;
    private String description;
    private Integer sortOrder;
}
