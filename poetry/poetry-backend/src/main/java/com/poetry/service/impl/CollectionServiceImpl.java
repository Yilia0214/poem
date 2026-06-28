package com.poetry.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poetry.dto.CollectionDTO;
import com.poetry.dto.FolderDTO;
import com.poetry.entity.Collection;
import com.poetry.entity.Folder;
import com.poetry.entity.Poetry;
import com.poetry.exception.BusinessException;
import com.poetry.mapper.CollectionMapper;
import com.poetry.mapper.FolderMapper;
import com.poetry.mapper.PoetryMapper;
import com.poetry.service.CollectionService;
import com.poetry.vo.CollectionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CollectionServiceImpl implements CollectionService {

    private final CollectionMapper collectionMapper;
    private final FolderMapper folderMapper;
    private final PoetryMapper poetryMapper;

    @Override
    @Transactional
    public void addCollection(Long userId, CollectionDTO dto) {
        Collection exist = collectionMapper.selectOne(new LambdaQueryWrapper<Collection>()
            .eq(Collection::getUserId, userId)
            .eq(Collection::getPoetryId, dto.getPoetryId()));
        if (exist != null) {
            throw new BusinessException("已经收藏过了");
        }
        
        Collection collection = new Collection();
        collection.setUserId(userId);
        collection.setPoetryId(dto.getPoetryId());
        collection.setFolderId(dto.getFolderId() != null ? dto.getFolderId() : 0L);
        collection.setNote(dto.getNote());
        collectionMapper.insert(collection);
        
        // 更新诗词收藏数
        Poetry poetry = poetryMapper.selectById(dto.getPoetryId());
        if (poetry != null) {
            poetry.setCollectCount(poetry.getCollectCount() + 1);
            poetryMapper.updateById(poetry);
        }
        
        // 更新收藏夹数量
        if (dto.getFolderId() != null && dto.getFolderId() > 0) {
            Folder folder = folderMapper.selectById(dto.getFolderId());
            if (folder != null) {
                folder.setCollectionCount(folder.getCollectionCount() + 1);
                folderMapper.updateById(folder);
            }
        }
    }

    @Override
    @Transactional
    public void removeCollection(Long userId, Long poetryId) {
        Collection collection = collectionMapper.selectOne(new LambdaQueryWrapper<Collection>()
            .eq(Collection::getUserId, userId)
            .eq(Collection::getPoetryId, poetryId));
        
        if (collection != null) {
            collectionMapper.deleteById(collection.getId());
            
            // 更新诗词收藏数
            Poetry poetry = poetryMapper.selectById(poetryId);
            if (poetry != null) {
                poetry.setCollectCount(Math.max(0, poetry.getCollectCount() - 1));
                poetryMapper.updateById(poetry);
            }
            
            // 更新收藏夹数量
            if (collection.getFolderId() != null && collection.getFolderId() > 0) {
                Folder folder = folderMapper.selectById(collection.getFolderId());
                if (folder != null) {
                    folder.setCollectionCount(Math.max(0, folder.getCollectionCount() - 1));
                    folderMapper.updateById(folder);
                }
            }
        }
    }

    @Override
    public IPage<CollectionVO> getCollectionPage(Long userId, Long folderId, Integer page, Integer size) {
        Page<CollectionVO> pageParam = new Page<>(page, size);
        return collectionMapper.selectCollectionPage(pageParam, userId, folderId);
    }

    @Override
    public List<Folder> getFolderList(Long userId) {
        return folderMapper.selectList(new LambdaQueryWrapper<Folder>()
            .eq(Folder::getUserId, userId)
            .orderByDesc(Folder::getCreateTime));
    }

    @Override
    public void addFolder(Long userId, FolderDTO dto) {
        Folder folder = new Folder();
        folder.setUserId(userId);
        folder.setName(dto.getName());
        folder.setDescription(dto.getDescription());
        folder.setIsPublic(dto.getIsPublic() != null ? dto.getIsPublic() : 0);
        folder.setCollectionCount(0);
        folderMapper.insert(folder);
    }

    @Override
    public void updateFolder(Long userId, FolderDTO dto) {
        Folder folder = folderMapper.selectById(dto.getId());
        if (folder == null || !folder.getUserId().equals(userId)) {
            throw new BusinessException("收藏夹不存在");
        }
        folder.setName(dto.getName());
        folder.setDescription(dto.getDescription());
        if (dto.getIsPublic() != null) {
            folder.setIsPublic(dto.getIsPublic());
        }
        folderMapper.updateById(folder);
    }

    @Override
    @Transactional
    public void deleteFolder(Long userId, Long folderId) {
        Folder folder = folderMapper.selectById(folderId);
        if (folder == null || !folder.getUserId().equals(userId)) {
            throw new BusinessException("收藏夹不存在");
        }
        
        // 将该收藏夹下的收藏移到默认收藏夹
        collectionMapper.selectList(new LambdaQueryWrapper<Collection>()
            .eq(Collection::getFolderId, folderId))
            .forEach(c -> {
                c.setFolderId(0L);
                collectionMapper.updateById(c);
            });
        
        folderMapper.deleteById(folderId);
    }

    @Override
    public boolean isCollected(Long userId, Long poetryId) {
        return collectionMapper.selectCount(new LambdaQueryWrapper<Collection>()
            .eq(Collection::getUserId, userId)
            .eq(Collection::getPoetryId, poetryId)) > 0;
    }

    @Override
    @Transactional
    public void batchRemoveCollections(Long userId, List<Long> collectionIds) {
        List<Collection> collections = collectionMapper.selectList(new LambdaQueryWrapper<Collection>()
            .eq(Collection::getUserId, userId)
            .in(Collection::getId, collectionIds));

        for (Collection collection : collections) {
            collectionMapper.deleteById(collection.getId());

            // 更新诗词收藏数
            Poetry poetry = poetryMapper.selectById(collection.getPoetryId());
            if (poetry != null) {
                poetry.setCollectCount(Math.max(0, poetry.getCollectCount() - 1));
                poetryMapper.updateById(poetry);
            }

            // 更新收藏夹数量
            if (collection.getFolderId() != null && collection.getFolderId() > 0) {
                Folder folder = folderMapper.selectById(collection.getFolderId());
                if (folder != null) {
                    folder.setCollectionCount(Math.max(0, folder.getCollectionCount() - 1));
                    folderMapper.updateById(folder);
                }
            }
        }
    }

    @Override
    @Transactional
    public void batchMoveCollections(Long userId, List<Long> collectionIds, Long folderId) {
        List<Collection> collections = collectionMapper.selectList(new LambdaQueryWrapper<Collection>()
            .eq(Collection::getUserId, userId)
            .in(Collection::getId, collectionIds));

        for (Collection collection : collections) {
            Long oldFolderId = collection.getFolderId();

            // 更新旧收藏夹计数
            if (oldFolderId != null && oldFolderId > 0) {
                Folder oldFolder = folderMapper.selectById(oldFolderId);
                if (oldFolder != null) {
                    oldFolder.setCollectionCount(Math.max(0, oldFolder.getCollectionCount() - 1));
                    folderMapper.updateById(oldFolder);
                }
            }

            // 移动到新收藏夹
            collection.setFolderId(folderId != null ? folderId : 0L);
            collectionMapper.updateById(collection);

            // 更新新收藏夹计数
            if (folderId != null && folderId > 0) {
                Folder newFolder = folderMapper.selectById(folderId);
                if (newFolder != null) {
                    newFolder.setCollectionCount(newFolder.getCollectionCount() + 1);
                    folderMapper.updateById(newFolder);
                }
            }
        }
    }
}
