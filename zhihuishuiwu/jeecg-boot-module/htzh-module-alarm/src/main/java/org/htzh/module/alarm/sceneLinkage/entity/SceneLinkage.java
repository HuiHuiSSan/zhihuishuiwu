package org.htzh.module.alarm.sceneLinkage.entity;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import org.htzh.common.jetlinks.common.entity.Term;
import org.htzh.common.jetlinks.iot.entity.rule.Trigger;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.htzh.common.jetlinks.iot.entity.scene.SceneAction;
import org.htzh.common.jetlinks.iot.entity.scene.SceneConditionAction;
import org.htzh.module.alarm.common.State;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 场景联动
 * @Author: jeecg-boot
 * @Date:   2025-07-28
 * @Version: V1.0
 */
@Data
//@TableName("scene_linkage")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="场景联动")
public class SceneLinkage implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private java.lang.String id;
	/**创建人*/
	@Excel(name = "创建人", width = 15)
    @Schema(description = "创建人")
    private java.lang.String creatorId;
	/**创建时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private java.util.Date createTime;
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
	/**告警名称*/
	@Excel(name = "告警名称", width = 15)
    @Schema(description = "告警名称")
    private java.lang.String name;
	/**触发器类型*/
	@Excel(name = "触发器类型", width = 15)
    @Schema(description = "触发器类型")
    private java.lang.String triggerType;
	/**触发器*/
	@Excel(name = "触发器", width = 15)
    @Schema(description = "触发器")
    private Trigger trigger;
	/**触发条件*/
	@Excel(name = "触发条件", width = 15)
    @Schema(description = "触发条件")
    private List<Term> terms;
	/**是否并行执行动作*/
	@Excel(name = "是否并行执行动作", width = 15)
    @Schema(description = "是否并行执行动作")
    private Boolean parallel;
	/**执行动作*/
	@Excel(name = "执行动作", width = 15)
    @Schema(description = "执行动作")
    private List<SceneAction> actions;
	/**动作分支*/
	@Excel(name = "动作分支", width = 15)
    @Schema(description = "动作分支")
    private List<SceneConditionAction>  branches;
	/**创建者名称*/
	@Excel(name = "创建者名称", width = 15)
    @Schema(description = "创建者名称")
    private java.lang.String creatorName;
	/**修改人*/
	@Excel(name = "修改人", width = 15)
    @Schema(description = "修改人")
    private java.lang.String modifierId;
	/**修改时间*/
	@Excel(name = "修改时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "修改时间")
    private java.util.Date modifyTime;
	/**修改人名称*/
	@Excel(name = "修改人名称", width = 15)
    @Schema(description = "修改人名称")
    private java.lang.String modifierName;
	/**启动时间*/
	@Excel(name = "启动时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "启动时间")
    private java.util.Date startTime;
	/**状态*/
	@Excel(name = "状态", width = 15)
    @Schema(description = "状态")
    private State state;
	/**扩展配置*/
	@Excel(name = "扩展配置", width = 15)
    @Schema(description = "扩展配置")
    private Map<String, Object> options;
	/**场景特性*/
	@Excel(name = "场景特性", width = 15)
    @Schema(description = "场景特性")
    private String[] features;
	/**说明*/
	@Excel(name = "说明", width = 15)
    @Schema(description = "说明")
    private java.lang.String description;


    private java.lang.String alarmConfigId;
}
