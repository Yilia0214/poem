package com.poetry.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poetry.common.Constants;
import com.poetry.dto.PoetryDTO;
import com.poetry.entity.Like;
import com.poetry.entity.Poetry;
import com.poetry.entity.PoetryTag;
import com.poetry.exception.BusinessException;
import com.poetry.mapper.*;
import com.poetry.service.CollectionService;
import com.poetry.service.PoetryService;
import com.poetry.service.TagService;
import com.poetry.vo.PoetryListVO;
import com.poetry.vo.PoetryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PoetryServiceImpl implements PoetryService {

    private final PoetryMapper poetryMapper;
    private final LikeMapper likeMapper;
    private final PoetryTagMapper poetryTagMapper;
    private final TagService tagService;
    private final CollectionService collectionService;

    @Override
    public IPage<PoetryListVO> getPoetryPage(Integer page, Integer size, Long dynastyId,
            Long categoryId, Long authorId, String keyword) {
        Page<PoetryListVO> pageParam = new Page<>(page, size);
        IPage<PoetryListVO> result = poetryMapper.selectPoetryPage(pageParam, dynastyId, categoryId, authorId, keyword);
        result.getRecords().forEach(vo -> vo.setTags(tagService.getTagsByPoetryId(vo.getId())));
        return result;
    }

    @Override
    public PoetryVO getPoetryDetail(Long id, Long userId) {
        PoetryVO vo = poetryMapper.selectPoetryDetail(id);
        if (vo == null) {
            throw new BusinessException("诗词不存在");
        }
        
        // 增加浏览次数
        Poetry poetry = poetryMapper.selectById(id);
        poetry.setViewCount(poetry.getViewCount() + 1);
        poetryMapper.updateById(poetry);
        vo.setViewCount(poetry.getViewCount());
        
        // 获取标签
        vo.setTags(tagService.getTagsByPoetryId(id));
        
        // 判断是否点赞和收藏
        if (userId != null) {
            Like like = likeMapper.selectOne(new LambdaQueryWrapper<Like>()
                .eq(Like::getUserId, userId)
                .eq(Like::getTargetId, id)
                .eq(Like::getTargetType, Constants.LIKE_TARGET_POETRY));
            vo.setIsLiked(like != null);
            vo.setIsCollected(collectionService.isCollected(userId, id));
        } else {
            vo.setIsLiked(false);
            vo.setIsCollected(false);
        }
        
        return vo;
    }

    @Override
    public List<PoetryListVO> getRandomPoetry(Integer count) {
        List<PoetryListVO> list = poetryMapper.selectRandomPoetry(count);
        list.forEach(vo -> vo.setTags(tagService.getTagsByPoetryId(vo.getId())));
        return list;
    }

    @Override
    public List<PoetryListVO> getHotPoetry(Integer count) {
        List<PoetryListVO> list = poetryMapper.selectHotPoetry(count);
        list.forEach(vo -> vo.setTags(tagService.getTagsByPoetryId(vo.getId())));
        return list;
    }

    @Override
    @Transactional
    public void likePoetry(Long poetryId, Long userId) {
        Like existLike = likeMapper.selectOne(new LambdaQueryWrapper<Like>()
            .eq(Like::getUserId, userId)
            .eq(Like::getTargetId, poetryId)
            .eq(Like::getTargetType, Constants.LIKE_TARGET_POETRY));
        if (existLike != null) {
            throw new BusinessException("已经点赞过了");
        }
        
        Like like = new Like();
        like.setUserId(userId);
        like.setTargetId(poetryId);
        like.setTargetType(Constants.LIKE_TARGET_POETRY);
        likeMapper.insert(like);
        
        Poetry poetry = poetryMapper.selectById(poetryId);
        poetry.setLikeCount(poetry.getLikeCount() + 1);
        poetryMapper.updateById(poetry);
    }

    @Override
    @Transactional
    public void unlikePoetry(Long poetryId, Long userId) {
        int deleted = likeMapper.delete(new LambdaQueryWrapper<Like>()
            .eq(Like::getUserId, userId)
            .eq(Like::getTargetId, poetryId)
            .eq(Like::getTargetType, Constants.LIKE_TARGET_POETRY));
        
        if (deleted > 0) {
            Poetry poetry = poetryMapper.selectById(poetryId);
            poetry.setLikeCount(Math.max(0, poetry.getLikeCount() - 1));
            poetryMapper.updateById(poetry);
        }
    }

    @Override
    @Transactional
    public void addPoetry(PoetryDTO dto) {
        Poetry poetry = new Poetry();
        copyDtoToEntity(dto, poetry);
        poetry.setViewCount(0);
        poetry.setLikeCount(0);
        poetry.setCollectCount(0);
        poetry.setStatus(dto.getStatus() != null ? dto.getStatus() : Constants.POETRY_STATUS_ON);
        poetryMapper.insert(poetry);
        
        // 保存标签关联
        if (dto.getTagIds() != null && !dto.getTagIds().isEmpty()) {
            for (Long tagId : dto.getTagIds()) {
                PoetryTag pt = new PoetryTag();
                pt.setPoetryId(poetry.getId());
                pt.setTagId(tagId);
                poetryTagMapper.insert(pt);
            }
        }
    }

    @Override
    @Transactional
    public void updatePoetry(PoetryDTO dto) {
        Poetry poetry = poetryMapper.selectById(dto.getId());
        if (poetry == null) {
            throw new BusinessException("诗词不存在");
        }
        
        copyDtoToEntity(dto, poetry);
        poetryMapper.updateById(poetry);
        
        // 更新标签关联
        poetryTagMapper.delete(new LambdaQueryWrapper<PoetryTag>()
            .eq(PoetryTag::getPoetryId, dto.getId()));
        if (dto.getTagIds() != null && !dto.getTagIds().isEmpty()) {
            for (Long tagId : dto.getTagIds()) {
                PoetryTag pt = new PoetryTag();
                pt.setPoetryId(dto.getId());
                pt.setTagId(tagId);
                poetryTagMapper.insert(pt);
            }
        }
    }

    @Override
    public void deletePoetry(Long id) {
        poetryMapper.deleteById(id);
        poetryTagMapper.delete(new LambdaQueryWrapper<PoetryTag>()
            .eq(PoetryTag::getPoetryId, id));
    }

    @Override
    public IPage<PoetryListVO> getAdminPoetryPage(Integer page, Integer size, Long dynastyId,
            Long categoryId, Long authorId, Integer status, String keyword) {
        Page<PoetryListVO> pageParam = new Page<>(page, size);
        return poetryMapper.selectAdminPoetryPage(pageParam, dynastyId, categoryId, authorId, status, keyword);
    }

    @Override
    public void updatePoetryStatus(Long id, Integer status) {
        Poetry poetry = poetryMapper.selectById(id);
        if (poetry == null) {
            throw new BusinessException("诗词不存在");
        }
        poetry.setStatus(status);
        poetryMapper.updateById(poetry);
    }

    @Override
    @Transactional
    public void batchDeletePoetry(Long[] ids) {
        for (Long id : ids) {
            deletePoetry(id);
        }
    }

    private void copyDtoToEntity(PoetryDTO dto, Poetry poetry) {
        poetry.setTitle(dto.getTitle());
        poetry.setAuthorId(dto.getAuthorId());
        poetry.setDynastyId(dto.getDynastyId());
        poetry.setCategoryId(dto.getCategoryId());
        poetry.setContent(dto.getContent());
        poetry.setTranslation(dto.getTranslation());
        poetry.setAnnotation(dto.getAnnotation());
        poetry.setAppreciation(dto.getAppreciation());
        poetry.setBackground(dto.getBackground());
        poetry.setAudioUrl(dto.getAudioUrl());
        if (dto.getStatus() != null) {
            poetry.setStatus(dto.getStatus());
        }
    }
}
