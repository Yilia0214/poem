package com.poetry.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poetry.dto.DynastyDTO;
import com.poetry.entity.Author;
import com.poetry.entity.Dynasty;
import com.poetry.exception.BusinessException;
import com.poetry.mapper.AuthorMapper;
import com.poetry.mapper.DynastyMapper;
import com.poetry.service.DynastyService;
import com.poetry.vo.AuthorVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DynastyServiceImpl implements DynastyService {

    private final DynastyMapper dynastyMapper;
    private final AuthorMapper authorMapper;

    @Override
    public List<Dynasty> getDynastyList() {
        return dynastyMapper.selectList(
            new LambdaQueryWrapper<Dynasty>().orderByAsc(Dynasty::getSortOrder));
    }

    @Override
    public Dynasty getDynastyDetail(Long id) {
        Dynasty dynasty = dynastyMapper.selectById(id);
        if (dynasty == null) {
            throw new BusinessException("朝代不存在");
        }
        return dynasty;
    }

    @Override
    public List<AuthorVO> getDynastyAuthors(Long dynastyId) {
        List<Author> authors = authorMapper.selectList(
            new LambdaQueryWrapper<Author>()
                .eq(Author::getDynastyId, dynastyId)
                .orderByDesc(Author::getPoemCount));
        
        Dynasty dynasty = dynastyMapper.selectById(dynastyId);
        String dynastyName = dynasty != null ? dynasty.getName() : "";
        
        return authors.stream().map(author -> {
            AuthorVO vo = new AuthorVO();
            BeanUtil.copyProperties(author, vo);
            vo.setDynastyName(dynastyName);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public void addDynasty(DynastyDTO dto) {
        Dynasty dynasty = new Dynasty();
        BeanUtil.copyProperties(dto, dynasty);
        dynastyMapper.insert(dynasty);
    }

    @Override
    public void updateDynasty(DynastyDTO dto) {
        Dynasty dynasty = dynastyMapper.selectById(dto.getId());
        if (dynasty == null) {
            throw new BusinessException("朝代不存在");
        }
        BeanUtil.copyProperties(dto, dynasty, "id", "createTime");
        dynastyMapper.updateById(dynasty);
    }

    @Override
    public void deleteDynasty(Long id) {
        Dynasty dynasty = dynastyMapper.selectById(id);
        if (dynasty == null) {
            throw new BusinessException("朝代不存在");
        }
        // 检查是否有关联的诗人
        Long count = authorMapper.selectCount(
            new LambdaQueryWrapper<Author>().eq(Author::getDynastyId, id));
        if (count > 0) {
            throw new BusinessException("该朝代下还有诗人，无法删除");
        }
        dynastyMapper.deleteById(id);
    }
}
