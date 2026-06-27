package com.poetry.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;
@Data
@TableName("battle_record")
public class BattleRecord {

    @TableId(type = IdType.AUTO)

    private Long id;


    private Long userId; // 用户ID

    private Integer score; // 本局得分

    private Integer maxCombo; // 最高连击

    private LocalDateTime createTime; // 对战时间

}
