package com.poetry.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poetry.dto.TagDTO;
import com.poetry.entity.PoetryTag;
import com.poetry.entity.Tag;
import com.poetry.exception.BusinessException;
import com.poetry.mapper.PoetryTagMapper;
import com.poetry.mapper.TagMapper;
import com.poetry.service.TagService;
import com.poetry.vo.TagVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TagServiceImpl implements TagService {

    private final TagMapper tagMapper;
    private final PoetryTagMapper poetryTagMapper;

    @Override
    public List<Tag> getTagList() {
        return tagMapper.selectList(
            new LambdaQueryWrapper<Tag>().orderByDesc(Tag::getUseCount));
    }

    @Override
    public List<TagVO> getTagsByPoetryId(Long poetryId) {
        return tagMapper.selectTagsByPoetryId(poetryId);
    }

    @Override
    public Tag getTagDetail(Long id) {
        Tag tag = tagMapper.selectById(id);
        if (tag == null) {
            throw new BusinessException("标签不存在");
        }
        return tag;
    }

    @Override
    public void addTag(TagDTO dto) {
        // 检查标签名是否已存在
        Tag exist = tagMapper.selectOne(
            new LambdaQueryWrapper<Tag>().eq(Tag::getName, dto.getName()));
        if (exist != null) {
            throw new BusinessException("标签名已存在");
        }
        Tag tag = new Tag();
        BeanUtil.copyProperties(dto, tag);
        tag.setUseCount(0);
        tagMapper.insert(tag);
    }

    @Override
    public void updateTag(TagDTO dto) {
        Tag tag = tagMapper.selectById(dto.getId());
        if (tag == null) {
            throw new BusinessException("标签不存在");
        }
        // 检查标签名是否已被其他标签使用
        Tag exist = tagMapper.selectOne(
            new LambdaQueryWrapper<Tag>()
                .eq(Tag::getName, dto.getName())
                .ne(Tag::getId, dto.getId()));
        if (exist != null) {
            throw new BusinessException("标签名已存在");
        }
        BeanUtil.copyProperties(dto, tag, "id", "useCount", "createTime");
        tagMapper.updateById(tag);
    }

    @Override
    public void deleteTag(Long id) {
        Tag tag = tagMapper.selectById(id);
        if (tag == null) {
            throw new BusinessException("标签不存在");
        }
        // 删除标签关联
        poetryTagMapper.delete(
            new LambdaQueryWrapper<PoetryTag>().eq(PoetryTag::getTagId, id));
        tagMapper.deleteById(id);
    }
}
