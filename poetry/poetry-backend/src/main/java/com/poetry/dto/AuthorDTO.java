package com.poetry.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AuthorDTO {
    private Long id;
    @NotBlank(message = "诗人姓名不能为空")
    private String name;
    private Long dynastyId;
    private String birthYear;
    private String deathYear;
    private String courtesyName;
    private String pseudonym;
    private String portrait;
    private String biography;
}
