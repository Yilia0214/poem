package com.poetry.controller;

import com.poetry.common.Result;
import com.poetry.service.BattleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/battle") // 👈 就是这里！加上了 /api 前缀，和前端严丝合缝！
public class BattleController {

    @Autowired
    private BattleService battleService;

    /**
     * 接收前端落笔提交的诗句
     */
    @PostMapping("/submit")
    public Result<Map<String, Object>> submitPoem(
            @RequestParam("playerInput") String playerInput,
            @RequestParam(value = "keyword", defaultValue = "月") String keyword) {

        // 呼叫对战引擎
        Map<String, Object> battleResult = battleService.playBattle(playerInput, keyword);
        return Result.success(battleResult);
    }
}