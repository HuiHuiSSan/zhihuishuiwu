package org.htzh.module.alarm.alarmRecord.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableLogic;
import org.htzh.common.jetlinks.common.enums.TermSpec;
import org.htzh.common.jetlinks.iot.entity.rule.AlarmConfigDetail;
import org.htzh.module.alarm.common.State;
import org.jeecg.common.constant.ProvinceCityArea;
import org.jeecg.common.util.SpringContextUtils;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 告警记录
 * @Author: jeecg-boot
 * @Date:   2025-07-25
 * @Version: V1.0
 */
@Data
//@TableName("alarm_record")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="告警记录")
public class AlarmRecord implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private java.lang.String id;
	/**更新人*/
    @Schema(description = "更新人")
    private java.lang.String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新日期")
    private java.util.Date updateTime;
	/**所属部门*/
    @Schema(description = "所属部门")
    private java.lang.String sysOrgCode;
	/**告警配置ID*/
	@Excel(name = "告警配置ID", width = 15)
    @Schema(description = "告警配置ID")
    private java.lang.String alarmConfigId;
	/**告警配置名称*/
	@Excel(name = "告警配置名称", width = 15)
    @Schema(description = "告警配置名称")
    private java.lang.String alarmName;
	/**告警目标类型*/
	@Excel(name = "告警目标类型", width = 15)
    @Schema(description = "告警目标类型")
    private java.lang.String targetType;
	/**告警目标Id*/
	@Excel(name = "告警目标Id", width = 15)
    @Schema(description = "告警目标Id")
    private java.lang.String targetId;
	/**告警目标Key*/
	@Excel(name = "告警目标Key", width = 15)
    @Schema(description = "告警目标Key")
    private java.lang.String targetKey;
	/**告警目标名称*/
	@Excel(name = "告警目标名称", width = 15)
    @Schema(description = "告警目标名称")
    private java.lang.String targetName;
	/**告警源类型*/
	@Excel(name = "告警源类型", width = 15)
    @Schema(description = "告警源类型")
    private java.lang.String sourceType;
	/**告警源Id*/
	@Excel(name = "告警源Id", width = 15)
    @Schema(description = "告警源Id")
    private java.lang.String sourceId;
	/**告警源名称*/
	@Excel(name = "告警源名称", width = 15)
    @Schema(description = "告警源名称")
    private java.lang.String sourceName;
	/**触发条件*/
	@Excel(name = "触发条件", width = 15)
    @Schema(description = "触发条件")
    private TermSpec termSpec;
	/**触发条件描述*/
	@Excel(name = "触发条件描述", width = 15)
    @Schema(description = "触发条件描述")
    private java.lang.String triggerDesc;
	/**告警原因描述*/
	@Excel(name = "告警原因描述", width = 15)
    @Schema(description = "告警原因描述")
    private java.lang.String actualDesc;
	/**当前首次告警时间*/
	@Excel(name = "当前首次告警时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "当前首次告警时间")
    private java.util.Date alarmTime;
	/**最近一次告警时间*/
	@Excel(name = "最近一次告警时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "最近一次告警时间")
    private java.util.Date lastAlarmTime;

    @Schema(description = "报警时间戳")
    private java.lang.Long alarmTimestamp;

	/**处理时间*/
	@Excel(name = "处理时间", width = 15)
    @Schema(description = "处理时间")
    private java.lang.String handleTime;
	/**告警级别*/
	@Excel(name = "告警级别", width = 15)
    @Schema(description = "告警级别")
    private java.lang.Integer level;
	/**告警记录状态*/
	@Excel(name = "告警记录状态", width = 15)
    @Schema(description = "告警记录状态")
    private State state;

    @Schema(description = "告警记录状态接参")
    private String stateCode;

	/**告警处理类型*/
	@Excel(name = "告警处理类型", width = 15)
    @Schema(description = "告警处理类型")
    private java.lang.String handleType;
	/**告警配置源*/
	@Excel(name = "告警配置源", width = 15)
    @Schema(description = "告警配置源")
    private java.lang.String alarmConfigSource;
	/**说明*/
	@Excel(name = "说明", width = 15)
    @Schema(description = "说明")
    private java.lang.String description;
	/**创建时间*/
    @Schema(description = "创建时间")
    private java.lang.String createTime;
	/**创建者ID*/
	@Excel(name = "创建者ID", width = 15)
    @Schema(description = "创建者ID")
    private java.lang.String creatorId;
}
