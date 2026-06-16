package com.poetry.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CollectionDTO {
    @NotNull(message = "诗词ID不能为空")
    private Long poetryId;
    private Long folderId;
    private String note;
}
