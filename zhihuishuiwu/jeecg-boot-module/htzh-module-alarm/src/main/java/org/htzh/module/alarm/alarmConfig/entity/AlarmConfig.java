package org.htzh.module.alarm.alarmConfig.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.htzh.common.jetlinks.iot.entity.rule.AlarmConfigDetail;
import org.htzh.common.jetlinks.iot.enums.rule.AlarmState;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.List;

/**
 * @Description: 报警配置
 * @Author: jeecg-boot
 * @Date: 2025-07-23
 * @Version: V1.0
 */
@Data
//@TableName("alarm_config")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description = "报警配置")
public class AlarmConfig implements Serializable {
    private static final long serialVersionUID = 1L;

    /**主键*/
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private java.lang.String id;
    /**所属部门*/
    @Schema(description = "所属部门")
    private java.lang.String sysOrgCode;
    /**名称*/
    @Excel(name = "名称", width = 15)
    @Schema(description = "名称")
    private java.lang.String name;
    /**告警目标类型*/
    @Excel(name = "告警目标类型", width = 15)
    @Schema(description = "告警目标类型")
    private java.lang.String targetType;
    /**告警级别*/
    @Excel(name = "告警级别", width = 15)
    @Schema(description = "告警级别")
    private java.lang.Integer level;

    private Integer[] levels;
    /**关联场景名称*/
    @Excel(name = "关联场景名称", width = 15)
    @Schema(description = "关联场景名称")
    private java.lang.String sceneName;
    /**关联场景Id*/
    @Excel(name = "关联场景Id", width = 15)
    @Schema(description = "关联场景Id")
    private java.lang.String sceneId;
    /**状态*/
    @Excel(name = "状态", width = 15)
    @Schema(description = "状态")
    private AlarmState state;
    /**场景触发类型*/
    @Excel(name = "场景触发类型", width = 15)
    @Schema(description = "场景触发类型")
    private java.lang.String sceneTriggerType;
    /**说明*/
    @Excel(name = "说明", width = 15)
    @Schema(description = "说明")
    private java.lang.String description;
    /**创建者ID*/
    @Excel(name = "创建者ID", width = 15)
    @Schema(description = "创建者ID")
    private java.lang.String creatorId;
    /**创建时间*/
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private java.util.Date createTime;
    /**创建者名称*/
    @Excel(name = "创建者名称", width = 15)
    @Schema(description = "创建者名称")
    private java.lang.String creatorName;
    /**更新者ID*/
    @Excel(name = "更新者ID", width = 15)
    @Schema(description = "更新者ID")
    private java.lang.String modifierid;
    /**更新时间*/
    @Excel(name = "更新时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间")
    private java.util.Date modifyTime;
    /**修改人名称*/
    @Excel(name = "修改人名称", width = 15)
    @Schema(description = "修改人名称")
    private java.lang.String modifierName;


    @Schema(description = "关联场景")
    private List<AlarmConfigDetail.SceneInfo> scene;

    @Data
    public static class AlarmState{
        private String text;
        private String value;
    }

}
