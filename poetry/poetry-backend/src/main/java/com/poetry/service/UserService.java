package com.poetry.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.poetry.dto.LoginDTO;
import com.poetry.dto.PasswordDTO;
import com.poetry.dto.RegisterDTO;
import com.poetry.dto.UserUpdateDTO;
import com.poetry.vo.LoginVO;
import com.poetry.vo.UserVO;
import org.springframework.web.multipart.MultipartFile;

public interface UserService {
    
    void register(RegisterDTO dto);
    
    LoginVO login(LoginDTO dto);
    
    UserVO getUserInfo(Long userId);
    
    void updateUser(Long userId, UserUpdateDTO dto);
    
    void updatePassword(Long userId, PasswordDTO dto);
    
    String uploadAvatar(Long userId, MultipartFile file);
    
    IPage<UserVO> getUserPage(Integer page, Integer size, String keyword);
    
    void updateUserStatus(Long userId, Integer status);
    
    void deleteUser(Long userId);
    
    void updateUserRole(Long userId, Integer role);
}
