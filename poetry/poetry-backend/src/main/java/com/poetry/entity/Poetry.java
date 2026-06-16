package com.poetry.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("poem_poetry")
public class Poetry {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private Long authorId;
    private Long dynastyId;
    private Long categoryId;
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
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
