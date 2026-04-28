package org.htzh.module.alarm.alarmHistoryInfo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import org.htzh.common.jetlinks.common.enums.TermSpec;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;


@Getter
@Setter
public class AlarmHistoryInfoB implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "告警数据ID")
    private String id;

    @Schema(description = "告警配置ID")
    private String alarmConfigId;

    @Schema(description = "告警配置名称")
    private String alarmConfigName;

    @Schema(description = "告警记录ID")
    private String alarmRecordId;

    @Schema(description = "告警级别")
    private int level;

    @Schema(description = "说明")
    private String description;

    @Schema(description = "告警时间")
    private Date alarmTime;

    @Schema(description = "告警目标类型")
    private String targetType;

    @Schema(description = "告警目标名称")
    private String targetName;

    @Schema(description = "告警目标Id")
    private String targetId;

    @Schema(description = "告警源类型")
    private String sourceType;

    @Schema(description = "告警源Id")
    private String sourceId;

    @Schema(description = "告警源名称")
    private String sourceName;

    @Schema(description = "告警信息")
    private String alarmInfo;

    @Schema(description = "绑定信息")
    private List<Map<String, Object>> bindings;

    @Schema(description = "创建者ID")
    private String creatorId;

    @Schema(description = "触发条件")
    private TermSpec termSpec;

    @Schema(description = "告警配置源")
    private String alarmConfigSource;

    @Schema(description = "触发条件描述")
    private String triggerDesc;

    @Schema(description = "告警原因描述")
    private String actualDesc;


}
