package org.htzh.common.jetlinks.iot.entity.rule;

import com.alibaba.druid.sql.ast.statement.SQLCreateTriggerStatement;
import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.htzh.common.jetlinks.iot.constants.rule.AlarmConstants;
import org.htzh.common.jetlinks.iot.enums.rule.AlarmState;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

@Data
@Schema(description = "告警配置")
public class AlarmConfigEntity implements Serializable {

    @Schema(description = "主键id")
    private String id;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "告警目标类型")
    private String targetType;

    @Schema(description = "告警级别")
    private Integer level;

    @Schema(description = "关联场景名称")
    @Deprecated
    private String sceneName;

    @Schema(description = "关联场景Id")
    @Deprecated
    private String sceneId;

    @TableField("enabled")
    @Schema(description = "状态")
    private AlarmState state;

    @Schema(description = "场景触发类型")
    @Deprecated
    private SQLCreateTriggerStatement.TriggerType sceneTriggerType;

    @Schema(description = "说明")
    private String description;

    @Schema(
            description = "创建者ID(只读)"
            , accessMode = Schema.AccessMode.READ_ONLY
    )
    private String creatorId;

    @Schema(
            description = "创建时间(只读)"
            , accessMode = Schema.AccessMode.READ_ONLY
    )
    private Long createTime;

    @Schema(
            description = "创建者名称(只读)"
            , accessMode = Schema.AccessMode.READ_ONLY
    )
    private String creatorName;

    @Schema(description = "更新者ID", accessMode = Schema.AccessMode.READ_ONLY)
    private String modifierId;

    @Schema(description = "更新时间")
    private Long modifyTime;

    @Schema(description = "修改人名称")
    private String modifierName;


    public Map<String, Object> toConfigMap() {
        Map<String, Object> configs = new HashMap<>();

        configs.put(AlarmConstants.ConfigKey.alarmConfigId, getId());
        configs.put(AlarmConstants.ConfigKey.alarmName, getName());
        configs.put(AlarmConstants.ConfigKey.level, getLevel());
        configs.put(AlarmConstants.ConfigKey.ownerId, getModifierId() == null ? getCreatorId() : getModifierId());
        configs.put(AlarmConstants.ConfigKey.targetType, getTargetType());
        configs.put(AlarmConstants.ConfigKey.state, getState().name());
        configs.put(AlarmConstants.ConfigKey.description, getDescription());

        return configs;
    }

//    public Map<String, Object> toConfigMap0(List<AssetBinding> bindings) {
//        Map<String, Object> configMap = toConfigMap();
//        configMap.put(AlarmConstants.ConfigKey.bindings, AssetsUtils.bindingsToMaps(bindings));
//        return configMap;
//    }
}
