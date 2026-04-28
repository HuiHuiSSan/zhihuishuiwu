package org.htzh.common.jetlinks.iot.entity.rule;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import org.htzh.common.jetlinks.common.enums.TermSpec;
import org.htzh.common.jetlinks.iot.enums.rule.AlarmRecordState;

@Getter
@Setter
@Schema(description = "告警记录")
public class AlarmRecordEntity {

    private String id;

    @Schema(description = "告警配置ID")
    private String alarmConfigId;

    @Schema(description = "告警配置名称")
    private String alarmName;

    @Schema(description = "告警目标类型")
    private String targetType;

    @Schema(description = "告警目标Id")
    private String targetId;

    @Schema(description = "告警目标Key")
    private String targetKey;

    @Schema(description = "告警目标名称")
    private String targetName;

    @Schema(description = "告警源类型")
    private String sourceType;

    @Schema(description = "告警源Id")
    private String sourceId;

    @Schema(description = "告警源名称")
    private String sourceName;

    @Schema(description = "触发条件")
    private TermSpec termSpec;

    @Schema(description = "触发条件描述")
    private String triggerDesc;

    @Schema(description = "告警原因描述")
    private String actualDesc;

    @Schema(description = "当前首次告警时间")
    private Long alarmTime;

    @Schema(description = "最近一次告警时间")
    private Long lastAlarmTime;

    @Schema(description = "处理时间")
    private Long handleTime;

    @Schema(description = "告警级别")
    private Integer level;

    @Schema(description = "告警记录状态")
    private AlarmRecordState state;

    @Schema(description = "告警处理类型")
    private String handleType;

    /**
     * 标识告警触发的配置来自什么业务功能
     */
    @Schema(description = "告警配置源")
    private String alarmConfigSource;

    @Schema(description = "说明")
    private String description;

    @Schema(
        description = "创建时间(只读)"
        , accessMode = Schema.AccessMode.READ_ONLY
    )
    private Long createTime;

    @Schema(
        description = "创建者ID(只读)"
        , accessMode = Schema.AccessMode.READ_ONLY
    )
    private String creatorId;
}
