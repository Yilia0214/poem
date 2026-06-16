package com.poetry.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AuthorVO {
    private Long id;
    private String name;
    private Long dynastyId;
    private String dynastyName;
    private String birthYear;
    private String deathYear;
    private String courtesyName;
    private String pseudonym;
    private String portrait;
    private String biography;
    private Integer poemCount;
    private LocalDateTime createTime;
}
