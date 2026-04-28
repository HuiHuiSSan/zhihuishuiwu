package org.htzh.common.jetlinks.iot.entity.rule;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;
import org.htzh.common.jetlinks.iot.service.rule.AlarmLevelService;


import java.util.List;

@Data
@Schema(description="告警级别")
public class AlarmLevelEntity {

    private String Id;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "配置信息")
    private List<AlarmLevelInfo> levels;

    @Schema(description = "说明")
    private String description;

    public static AlarmLevelEntity of(List<AlarmLevelInfo> levels){
        AlarmLevelEntity entity = new AlarmLevelEntity();
        entity.setLevels(levels);
        return entity;
    }

    public static AlarmLevelEntity defaultOf(List<AlarmLevelInfo> levels){
        AlarmLevelEntity entity = new AlarmLevelEntity();
        entity.setId(AlarmLevelService.DEFAULT_ALARM_ID);
        entity.setName("default");
        entity.setDescription("default");
        entity.setLevels(levels);
        return entity;
    }
}