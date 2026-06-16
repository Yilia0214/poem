package com.poetry.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poetry.dto.AuthorDTO;
import com.poetry.entity.Author;
import com.poetry.entity.Dynasty;
import com.poetry.exception.BusinessException;
import com.poetry.mapper.AuthorMapper;
import com.poetry.mapper.DynastyMapper;
import com.poetry.mapper.PoetryMapper;
import com.poetry.service.AuthorService;
import com.poetry.service.FileService;
import com.poetry.vo.AuthorVO;
import com.poetry.vo.PoetryListVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthorServiceImpl implements AuthorService {

    private final AuthorMapper authorMapper;
    private final DynastyMapper dynastyMapper;
    private final PoetryMapper poetryMapper;
    private final FileService fileService;

    @Override
    public IPage<AuthorVO> getAuthorPage(Integer page, Integer size, Long dynastyId, String keyword) {
        Page<Author> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Author> wrapper = new LambdaQueryWrapper<>();
        if (dynastyId != null) {
            wrapper.eq(Author::getDynastyId, dynastyId);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Author::getName, keyword);
        }
        wrapper.orderByDesc(Author::getPoemCount);
        
        IPage<Author> authorPage = authorMapper.selectPage(pageParam, wrapper);
        return authorPage.convert(this::toAuthorVO);
    }

    @Override
    public AuthorVO getAuthorDetail(Long id) {
        Author author = authorMapper.selectById(id);
        if (author == null) {
            throw new BusinessException("诗人不存在");
        }
        return toAuthorVO(author);
    }

    @Override
    public IPage<PoetryListVO> getAuthorPoems(Long authorId, Integer page, Integer size) {
        Page<PoetryListVO> pageParam = new Page<>(page, size);
        return poetryMapper.selectPoetryPage(pageParam, null, null, authorId, null);
    }

    @Override
    public List<AuthorVO> getFamousAuthors(Integer count) {
        LambdaQueryWrapper<Author> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Author::getPoemCount).last("LIMIT " + count);
        List<Author> authors = authorMapper.selectList(wrapper);
        return authors.stream().map(this::toAuthorVO).collect(Collectors.toList());
    }

    @Override
    public void addAuthor(AuthorDTO dto) {
        Author author = new Author();
        BeanUtil.copyProperties(dto, author);
        author.setPoemCount(0);
        authorMapper.insert(author);
    }

    @Override
    public void updateAuthor(AuthorDTO dto) {
        Author author = authorMapper.selectById(dto.getId());
        if (author == null) {
            throw new BusinessException("诗人不存在");
        }
        BeanUtil.copyProperties(dto, author, "id", "poemCount", "createTime");
        authorMapper.updateById(author);
    }

    @Override
    public String uploadPortrait(Long authorId, MultipartFile file) {
        String portraitUrl = fileService.uploadFile(file, "portrait/");
        
        Author author = authorMapper.selectById(authorId);
        if (author != null) {
            author.setPortrait(portraitUrl);
            authorMapper.updateById(author);
        }
        
        return portraitUrl;
    }

    @Override
    public void deleteAuthor(Long id) {
        Author author = authorMapper.selectById(id);
        if (author == null) {
            throw new BusinessException("诗人不存在");
        }
        authorMapper.deleteById(id);
    }

    @Override
    public void batchDeleteAuthor(Long[] ids) {
        for (Long id : ids) {
            deleteAuthor(id);
        }
    }

    private AuthorVO toAuthorVO(Author author) {
        AuthorVO vo = new AuthorVO();
        BeanUtil.copyProperties(author, vo);
        if (author.getDynastyId() != null) {
            Dynasty dynasty = dynastyMapper.selectById(author.getDynastyId());
            if (dynasty != null) {
                vo.setDynastyName(dynasty.getName());
            }
        }
        return vo;
    }
}
