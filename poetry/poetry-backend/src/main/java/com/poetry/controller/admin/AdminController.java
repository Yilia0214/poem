package com.poetry.controller.admin;

import com.poetry.common.Result;
import com.poetry.service.AdminService;
import com.poetry.vo.DashboardVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员统计接口
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/statistics")
    public Result<DashboardVO> getStatistics() {
        DashboardVO vo = adminService.getDashboardStatistics();
        return Result.success(vo);
    }
}
