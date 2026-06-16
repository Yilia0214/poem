package com.poetry.service.impl;

import com.poetry.exception.BusinessException;
import com.poetry.service.FileService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileServiceImpl implements FileService {

    @Value("${upload.path}")
    private String uploadPath;

    @Override
    public String uploadFile(MultipartFile file, String subPath) {
        if (file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }
        
        String originalFilename = file.getOriginalFilename();
        String suffix = originalFilename != null ? 
            originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
        String newFilename = UUID.randomUUID().toString().replace("-", "") + suffix;
        
        // 使用绝对路径，基于用户工作目录
        Path basePath = Paths.get(System.getProperty("user.dir"), uploadPath, subPath);
        File dir = basePath.toFile();
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        try {
            File destFile = new File(dir, newFilename);
            file.transferTo(destFile);
            return "/uploads/" + subPath + newFilename;
        } catch (IOException e) {
            e.printStackTrace();
            throw new BusinessException("文件上传失败: " + e.getMessage());
        }
    }
}
