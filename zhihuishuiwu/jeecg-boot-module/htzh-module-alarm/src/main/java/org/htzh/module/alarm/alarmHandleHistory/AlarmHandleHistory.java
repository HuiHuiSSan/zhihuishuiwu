package org.htzh.module.alarm.alarmHandleHistory;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import org.htzh.common.jetlinks.common.enums.TermSpec;
import org.htzh.module.alarm.common.State;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;


@Getter
@Setter
@Schema(description = "告警处理记录")
public class AlarmHandleHistory {

    private String id;

    @Schema(description = "告警配置ID")
    private String alarmId;

    @Schema(description = "告警记录Id")
    private String alarmRecordId;

    @Schema(description = "告警处理类型")
    private String handleType;

    @Schema(description = "说明")
    private String description;

    @Schema(description = "处理时间")
    private Date handleTime;

    @Schema(description = "告警时间")

    private Date alarmTime;

    @Schema(description = "告警处理状态")
    private State state;

    @Schema(description = "告警目标类型")
    private String targetType;

    @Schema(description = "告警目标Id")
    private String targetId;

    @Schema(description = "告警目标名称")
    private String targetName;

    @Schema(description = "告警源类型")
    private String sourceType;

    @Schema(description = "告警源Id")
    private String sourceId;

    @Schema(description = "告警源名称")
    private String sourceName;

    @Schema(description = "告警级别")
    private Integer level;

    @Schema(description = "触发条件")
    private TermSpec termSpec;

    @Schema(description = "触发条件描述")
    private String triggerDesc;

    @Schema(description = "告警原因描述")
    private String actualDesc;

    /**
     * 告警流水。每次告警到结束告警唯一
     */
    @Schema(description = "告警流水号")
    private String serialNumber;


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

}
