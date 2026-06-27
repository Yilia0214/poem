package com.poetry.service;

import java.util.Map;

public interface BattleService {

    /**
     * 曲水流觞对战核心引擎
     *
     * @param playerInput 玩家输入的诗句
     * @param keyword     本轮飞花令的关键字（如“月”）
     * @return 返回对决结果和AI的回应
     */
    Map<String, Object> playBattle(String playerInput, String keyword,String npcName);
}
