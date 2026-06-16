package com.poetry.vo;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class DashboardVO {
    private Long userCount;
    private Long poetryCount;
    private Long authorCount;
    private Long commentCount;
    private Long todayUserCount;
    private Long todayCommentCount;
    
    // 新增统计字段
    private Long collectionCount;
    private Long likeCount;
    private Long dynastyCount;
    private Long categoryCount;
    private Long tagCount;
    
    // 图表数据
    private List<Map<String, Object>> dynastyPoetryStats;  // 各朝代诗词数量统计
    private List<Map<String, Object>> categoryPoetryStats; // 各分类诗词数量统计
}
