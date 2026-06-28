package com.poetry.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class BatchCollectionDTO {
    @NotEmpty(message = "收藏ID列表不能为空")
    private List<Long> collectionIds;
    private Long folderId;
}
