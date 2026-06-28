package com.poetry.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.poetry.dto.BatchCollectionDTO;
import com.poetry.dto.CollectionDTO;
import com.poetry.dto.FolderDTO;
import com.poetry.entity.Folder;
import com.poetry.vo.CollectionVO;

import java.util.List;

public interface CollectionService {

    void addCollection(Long userId, CollectionDTO dto);

    void removeCollection(Long userId, Long poetryId);

    IPage<CollectionVO> getCollectionPage(Long userId, Long folderId, Integer page, Integer size);

    List<Folder> getFolderList(Long userId);

    void addFolder(Long userId, FolderDTO dto);

    void updateFolder(Long userId, FolderDTO dto);

    void deleteFolder(Long userId, Long folderId);

    boolean isCollected(Long userId, Long poetryId);

    void batchRemoveCollections(Long userId, List<Long> collectionIds);

    void batchMoveCollections(Long userId, List<Long> collectionIds, Long folderId);
}
