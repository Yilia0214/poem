package com.poetry.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poetry.entity.BattleRecord;import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.Map;
@Mapper
public interface BattleRecordMapper extends BaseMapper<BattleRecord> {



    /**

     * 高级聚合查询：一键查出用户的总场次、历史最高分、最高连击

     */

    @Select("SELECT " +

            "COUNT(*) as totalGamesPlayed, " +

            "IFNULL(MAX(score), 0) as highestScoreRecord, " +

            "IFNULL(MAX(max_combo), 0) as highestComboRecord " +

            "FROM battle_record WHERE user_id = #{userId}")

    Map<String, Object> getDashboardStats(Long userId);

}