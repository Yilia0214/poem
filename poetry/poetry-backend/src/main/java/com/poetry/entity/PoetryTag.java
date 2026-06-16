package com.poetry.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("poem_poetry_tag")
public class PoetryTag {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long poetryId;
    private Long tagId;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
