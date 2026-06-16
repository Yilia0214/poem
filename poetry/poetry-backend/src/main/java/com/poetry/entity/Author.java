package com.poetry.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("poem_author")
public class Author {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private Long dynastyId;
    private String birthYear;
    private String deathYear;
    private String courtesyName;
    private String pseudonym;
    private String portrait;
    private String biography;
    private Integer poemCount;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
