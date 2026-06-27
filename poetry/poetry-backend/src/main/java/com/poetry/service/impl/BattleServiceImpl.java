package com.poetry.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.poetry.entity.Poetry;
import com.poetry.mapper.PoetryMapper;
import com.poetry.service.BattleService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BattleServiceImpl implements BattleService {

    private final PoetryMapper poetryMapper;

    // 直接复用你项目中原有的 Spring AI 组件
    private final ChatClient.Builder chatClientBuilder;

    @Override
    public Map<String, Object> playBattle(String playerInput, String keyword,String npcName) {
        Map<String, Object> response = new HashMap<>();

        // 1. 基础规则校验（O(1)复杂度）
        if (!playerInput.contains(keyword)) {
            response.put("success", false);
            response.put("message", "哈哈哈，此句无‘" + keyword + "’，不合规矩，罚酒一杯！");
            return response;
        }

        // 2. 双层真实性校验 (防止本地库数据太少造成误判)
        boolean isValidPoem = verifyPoemAuthenticity(playerInput);
        if (!isValidPoem) {
            response.put("success", false);
            response.put("message", "小友莫不是在诓老夫？古韵中未曾听闻此句，罚酒！");
            return response;
        }

        // 3. 校验通过，调用千问生成 AI 应对诗句 (传入 npcName)
        String npcReply = generateNpcReply(playerInput, keyword, npcName);
        response.put("success", true);
        response.put("message", npcReply);
        return response;
    }

    private boolean verifyPoemAuthenticity(String input) {
        // 第一层：本地 MySQL 极速检索
        QueryWrapper<Poetry> queryWrapper = new QueryWrapper<>();
        queryWrapper.like("content", input.trim());
        Long count = poetryMapper.selectCount(queryWrapper);
        if (count != null && count > 0) {
            return true; // 本地库命中，直接放行
        }

        // 第二层：本地没查到，调用 Spring AI 兜底鉴真假
        String prompt = "你是一个无情的古诗词裁判。请判断以下句子是否是真实的中国古典诗词。不要解释，只需严格输出'true'或'false'。\n句子：" + input;
        String result = callAi(prompt);
        return result != null && result.toLowerCase().contains("true");
    }

    private String generateNpcReply(String playerInput, String keyword, String npcName) {
        // 生成一个随机数，强迫大模型每次生成的思维路径产生偏移，打破“复读机”效应
        long randomSeed = System.currentTimeMillis() % 1000;

        String prompt = String.format(
                "你现在是古代著名文人【%s】。我们正在玩飞花令，关键字是'%s'。玩家刚才对出了：'%s'。" +
                        "请你作为【%s】，严格在古诗词库中【随机】挑选一句包含'%s'字的真实古诗词作为反击。" +
                        "要求：\n" +
                        "1. 必须是一句真实的古诗词，绝不能自己编造。\n" +
                        "2. 尽量选择冷门、少见的诗句，【绝对不要】使用大家耳熟能详的基础诗句。\n" +
                        "3. 附带一句符合【%s】身份性格的简短对话（对话放在诗句之后）。不要有多余的废话。\n" +
                        "(当前系统随机种子：%d，请确保本次回答与之前的回答不同)",
                npcName, keyword, playerInput, npcName, keyword, npcName, randomSeed
        );
        return callAi(prompt);
    }


    /**
     * 统一封装的 Spring AI 调用方法
     */
    private String callAi(String promptText) {
        try {
            return chatClientBuilder.build().prompt()
                    .user(promptText)
                    .call()
                    .content();
        } catch (Exception e) {
            e.printStackTrace();
            return "老夫今日不胜酒力，这回合算你赢了。"; // API挂掉时的幽默降级
        }
    }
}
