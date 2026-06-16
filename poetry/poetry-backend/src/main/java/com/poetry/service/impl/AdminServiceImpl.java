package com.poetry.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poetry.common.Constants;
import com.poetry.entity.*;
import com.poetry.mapper.*;
import com.poetry.service.AdminService;
import com.poetry.vo.DashboardVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserMapper userMapper;
    private final PoetryMapper poetryMapper;
    private final AuthorMapper authorMapper;
    private final CommentMapper commentMapper;
    private final CollectionMapper collectionMapper;
    private final LikeMapper likeMapper;
    private final DynastyMapper dynastyMapper;
    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;

    @Override
    public DashboardVO getDashboardStatistics() {
        DashboardVO vo = new DashboardVO();
        
        // 基础统计
        vo.setUserCount(userMapper.selectCount(null));
        vo.setPoetryCount(poetryMapper.selectCount(
            new LambdaQueryWrapper<Poetry>().eq(Poetry::getStatus, Constants.POETRY_STATUS_ON)));
        vo.setAuthorCount(authorMapper.selectCount(null));
        vo.setCommentCount(commentMapper.selectCount(
            new LambdaQueryWrapper<Comment>().eq(Comment::getStatus, Constants.COMMENT_STATUS_NORMAL)));
        
        // 新增统计
        vo.setCollectionCount(collectionMapper.selectCount(null));
        vo.setLikeCount(likeMapper.selectCount(null));
        vo.setDynastyCount(dynastyMapper.selectCount(null));
        vo.setCategoryCount(categoryMapper.selectCount(null));
        vo.setTagCount(tagMapper.selectCount(null));
        
        // 今日统计
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        vo.setTodayUserCount(userMapper.selectCount(
            new LambdaQueryWrapper<User>().ge(User::getCreateTime, todayStart)));
        vo.setTodayCommentCount(commentMapper.selectCount(
            new LambdaQueryWrapper<Comment>()
                .eq(Comment::getStatus, Constants.COMMENT_STATUS_NORMAL)
                .ge(Comment::getCreateTime, todayStart)));
        
        // 各朝代诗词数量统计（用于柱状图）
        List<Map<String, Object>> dynastyStats = new ArrayList<>();
        List<Dynasty> dynasties = dynastyMapper.selectList(
            new LambdaQueryWrapper<Dynasty>().orderByAsc(Dynasty::getSortOrder));
        for (Dynasty dynasty : dynasties) {
            Map<String, Object> stat = new HashMap<>();
            stat.put("name", dynasty.getName());
            Long count = poetryMapper.selectCount(
                new LambdaQueryWrapper<Poetry>()
                    .eq(Poetry::getDynastyId, dynasty.getId())
                    .eq(Poetry::getStatus, Constants.POETRY_STATUS_ON));
            stat.put("count", count);
            dynastyStats.add(stat);
        }
        vo.setDynastyPoetryStats(dynastyStats);
        
        // 各分类诗词数量统计（用于饼图）
        List<Map<String, Object>> categoryStats = new ArrayList<>();
        List<Category> categories = categoryMapper.selectList(
            new LambdaQueryWrapper<Category>().eq(Category::getParentId, 0L));
        for (Category category : categories) {
            Map<String, Object> stat = new HashMap<>();
            stat.put("name", category.getName());
            Long count = poetryMapper.selectCount(
                new LambdaQueryWrapper<Poetry>()
                    .eq(Poetry::getCategoryId, category.getId())
                    .eq(Poetry::getStatus, Constants.POETRY_STATUS_ON));
            stat.put("value", count);
            categoryStats.add(stat);
        }
        vo.setCategoryPoetryStats(categoryStats);
        
        return vo;
    }
}
