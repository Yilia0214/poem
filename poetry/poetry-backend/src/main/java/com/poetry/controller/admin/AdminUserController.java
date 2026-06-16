package com.poetry.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.poetry.common.Result;
import com.poetry.service.UserService;
import com.poetry.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/user")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService userService;

    @GetMapping("/list")
    public Result<IPage<UserVO>> getUserList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword) {
        IPage<UserVO> result = userService.getUserPage(page, size, keyword);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<UserVO> getUserDetail(@PathVariable Long id) {
        UserVO vo = userService.getUserInfo(id);
        return Result.success(vo);
    }

    @PutMapping("/status/{id}")
    public Result<Void> updateUserStatus(
            @PathVariable Long id,
            @RequestParam Integer status) {
        userService.updateUserStatus(id, status);
        return Result.success("更新成功", null);
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success("删除成功", null);
    }

    @PutMapping("/role/{id}")
    public Result<Void> updateUserRole(
            @PathVariable Long id,
            @RequestParam Integer role) {
        userService.updateUserRole(id, role);
        return Result.success("更新成功", null);
    }
}
