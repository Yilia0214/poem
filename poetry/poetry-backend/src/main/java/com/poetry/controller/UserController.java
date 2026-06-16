package com.poetry.controller;

import com.poetry.common.Result;
import com.poetry.dto.LoginDTO;
import com.poetry.dto.PasswordDTO;
import com.poetry.dto.RegisterDTO;
import com.poetry.dto.UserUpdateDTO;
import com.poetry.security.SecurityUtils;
import com.poetry.service.UserService;
import com.poetry.vo.LoginVO;
import com.poetry.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO dto) {
        userService.register(dto);
        return Result.success("注册成功", null);
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        LoginVO loginVO = userService.login(dto);
        return Result.success("登录成功", loginVO);
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success("退出成功", null);
    }

    @GetMapping("/info")
    public Result<UserVO> getUserInfo() {
        Long userId = SecurityUtils.getUserId();
        UserVO userVO = userService.getUserInfo(userId);
        return Result.success(userVO);
    }

    @PutMapping("/update")
    public Result<Void> updateUser(@Valid @RequestBody UserUpdateDTO dto) {
        Long userId = SecurityUtils.getUserId();
        userService.updateUser(userId, dto);
        return Result.success("更新成功", null);
    }

    @PutMapping("/password")
    public Result<Void> updatePassword(@Valid @RequestBody PasswordDTO dto) {
        Long userId = SecurityUtils.getUserId();
        userService.updatePassword(userId, dto);
        return Result.success("密码修改成功", null);
    }

    @PostMapping("/avatar")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        Long userId = SecurityUtils.getUserId();
        String avatarUrl = userService.uploadAvatar(userId, file);
        return Result.success("上传成功", avatarUrl);
    }
}
