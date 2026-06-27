package com.poetry.controller;

import com.poetry.common.Result;
import com.poetry.entity.BattleRecord;
import com.poetry.mapper.BattleRecordMapper;
import com.poetry.service.BattleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/battle")
public class BattleController {

    @Autowired
    private BattleService battleService;

    @Autowired
    private BattleRecordMapper battleRecordMapper;

    /**
     * 接收前端落笔提交的诗句
     */
    @PostMapping("/submit")
    public Result<Map<String, Object>> submitPoem(
            @RequestParam("playerInput") String playerInput,
            @RequestParam(value = "keyword", defaultValue = "月") String keyword, // 👈 注意这里，修复成了逗号
            @RequestParam(value = "npcName", defaultValue = "李白") String npcName) { // 👈 右括号和花括号移到了这里

        // 呼叫对战引擎，传入 npcName
        Map<String, Object> battleResult = battleService.playBattle(playerInput, keyword, npcName);
        return Result.success(battleResult);
    }

    /**
     * 结算时：保存本局战绩落库
     */
    @PostMapping("/saveRecord")
    public Result<String> saveRecord(@RequestParam("score") Integer score,
                                     @RequestParam("maxCombo") Integer maxCombo) {
        BattleRecord record = new BattleRecord();
        record.setUserId(1L); // 暂时默认保存给ID为1的用户
        record.setScore(score);
        record.setMaxCombo(maxCombo);
        record.setCreateTime(LocalDateTime.now());

        battleRecordMapper.insert(record);
        return Result.success("战绩归档成功！");
    }

    /**
     * 打开看板时：拉取用户真实战绩雷达数据
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        // 直接调取神级聚合 SQL
        Map<String, Object> stats = battleRecordMapper.getDashboardStats(1L);
        return Result.success(stats);
    }
}