package com.poetry.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poetry.entity.Collection;
import com.poetry.vo.CollectionVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CollectionMapper extends BaseMapper<Collection> {

    IPage<CollectionVO> selectCollectionPage(Page<CollectionVO> page,
        @Param("userId") Long userId,
        @Param("folderId") Long folderId);

    int deleteBatchByIds(@Param("ids") List<Long> ids);
}
