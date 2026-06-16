package com.poetry.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("poem_dynasty")
public class Dynasty {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private Integer startYear;
    private Integer endYear;
    private String description;
    private Integer sortOrder;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
