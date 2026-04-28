package org.jeecg.modules.inspection.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;
import java.util.List;

import com.baomidou.mybatisplus.annotation.*;
import org.jeecg.common.constant.ProvinceCityArea;
import org.jeecg.common.util.SpringContextUtils;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.jeecg.modules.managesystem.entity.TFiles;
import org.jeecgframework.poi.excel.annotation.ExcelIgnore;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 巡检记录
 * @Author: jeecg-boot
 * @Date:   2025-07-15
 * @Version: V1.0
 */
@Data
@TableName("inspection_record")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="巡检记录")
public class InspectionRecord implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键id*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键id")
    private java.lang.String id;
	/**任务编号*/
	@Excel(name = "任务编号", width = 15)
    @Schema(description = "任务编号")
    private java.lang.String taskCode;
	/**巡检任务名称*/
	@Excel(name = "巡检任务名称", width = 15)
    @Schema(description = "巡检任务名称")
    private java.lang.String taskName;
	/**任务状态（0 待处理 1 已完成 4 在巡 ）*/
	@Excel(name = "任务状态", width = 15,dicCode = "task_status")
    @Schema(description = "任务状态（0 待处理 1 已完成 4 在巡 ）")
    private java.lang.String taskStatus;
	/**任务类型（1日常 2临时）*/
	@Excel(name = "任务类型", width = 15, replace = { "日常_1", "临时_2" })
    @Schema(description = "任务类型（1日常 2临时）")
    private java.lang.String taskType;
	/**派发人*/
	@Excel(name = "派发人", width = 15)
    @Schema(description = "派发人")
    private java.lang.String dispatcher;
	/**巡检人id*/
//	@Excel(name = "巡检人id", width = 15)
    @Schema(description = "巡检人id")
    private java.lang.String inspectionId;
	/**巡检人名称*/
	@Excel(name = "巡检人名称", width = 15)
    @Schema(description = "巡检人名称")
    private java.lang.String inspectionBy;
    /**巡检人联系方式*/
    @Excel(name = "巡检人联系方式", width = 15)
    @Schema(description = "巡检人联系方式")
    private java.lang.String inspectionPhone;
	/**巡查对象id*/
//	@Excel(name = "巡查对象id", width = 15)
    @Schema(description = "巡查对象id")
    private java.lang.String objectId;
	/**巡查对象名称*/
	@Excel(name = "巡查对象名称", width = 15)
    @Schema(description = "巡查对象名称")
    private java.lang.String objectName;
	/**巡检方式（1：巡检点巡查 2：巡检路线巡查）*/
	@Excel(name = "巡检方式", width = 15, replace = { "巡检点巡查_1", "巡检路线巡查_2" })
    @Schema(description = "巡检方式（1：巡检点巡查 2：巡检路线巡查）")
    private java.lang.String inspectionType;
	/**巡查点id*/
//	@Excel(name = "巡查点id", width = 15)
    @Schema(description = "巡查点id")
    private java.lang.String dropId;
	/**巡查点编号*/
	@Excel(name = "巡查点编号", width = 15)
    @Schema(description = "巡查点编号")
    private java.lang.String dropCode;
	/**巡查点名称*/
	@Excel(name = "巡查点名称", width = 15)
    @Schema(description = "巡查点名称")
    private java.lang.String dropName;
	/**巡检路线id*/
//	@Excel(name = "巡检路线id", width = 15)
    @Schema(description = "巡检路线id")
    private java.lang.String routeId;
	/**巡检路线编号*/
	@Excel(name = "巡检路线编号", width = 15)
    @Schema(description = "巡检路线编号")
    private java.lang.String routeCode;
	/**巡检路线名称*/
	@Excel(name = "巡检路线名称", width = 15)
    @Schema(description = "巡检路线名称")
    private java.lang.String routeName;
	/**巡检周期*/
	@Excel(name = "巡检周期", width = 15)
    @Schema(description = "巡检周期")
    private java.lang.Long inspectionCycle;
    /**巡检周期单位*/
    @Excel(name = "巡检周期单位", width = 15,dicCode = "cycle_unit")
    @Schema(description = "巡检周期单位")
    private java.lang.String cycleUnit;
	/**预计巡检时长*/
	@Excel(name = "预计巡检时长", width = 15)
    @Schema(description = "预计巡检时长")
    private java.lang.Integer expectedInspectionDuration;
	/**打卡位置*/
//	@Excel(name = "打卡位置", width = 15)
    @Schema(description = "打卡位置")
    private java.lang.String checkInLocation;
	/**巡检人部门ID*/
//	@Excel(name = "巡检人部门ID", width = 15)
    @Schema(description = "巡检人部门ID")
    private java.lang.String inspectionDeptId;
	/**计划开始时间（时分秒）*/
	@Excel(name = "计划开始时间（时分秒）", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "计划开始时间（时分秒）")
    private java.util.Date plannedStartTime;
    /**计划结束时间（时分秒）*/
    @Excel(name = "计划结束时间（时分秒）", width = 15, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "计划结束时间（时分秒）")
    private java.util.Date plannedEndTime;
	/**实际开始时间（时分秒）*/
	@Excel(name = "实际开始时间（时分秒）", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd  HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd  HH:mm:ss")
    @Schema(description = "实际开始时间（时分秒）")
    private java.util.Date actualStartTime;
	/**实际结束时间（时分秒）*/
	@Excel(name = "实际结束时间（时分秒）", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "实际结束时间（时分秒）")
    private java.util.Date actualEndTime;
	/**打卡时间（时分秒）*/
//	@Excel(name = "打卡时间（时分秒）", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "打卡时间（时分秒）")
    private java.util.Date checkInTime;
	/**计划id*/
//	@Excel(name = "计划id", width = 15)
    @Schema(description = "计划id")
    private java.lang.String planId;
	/**巡检人部门名称*/
//	@Excel(name = "巡检人部门名称", width = 15)
    @Schema(description = "巡检人部门名称")
    private java.lang.String inspectionDeptName;
	/**派发时间（时分秒）*/
	@Excel(name = "派发时间（时分秒）", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "派发时间（时分秒）")
    private java.util.Date dispatchTime;
	/**巡检内容*/
	@Excel(name = "巡检内容", width = 15)
    @Schema(description = "巡检内容")
    private java.lang.String inspectionContent;
	/**指派人id*/
//	@Excel(name = "指派人id", width = 15)
    @Schema(description = "指派人id")
    private java.lang.String assignById;
	/**指派人*/
//	@Excel(name = "指派人", width = 15)
    @Schema(description = "指派人")
    private java.lang.String assignBy;
	/**指派人部门id*/
//	@Excel(name = "指派人部门id", width = 15)
    @Schema(description = "指派人部门id")
    private java.lang.String assignDeptId;
	/**指派人部门*/
//	@Excel(name = "指派人部门", width = 15)
    @Schema(description = "指派人部门")
    private java.lang.String assignDeptName;
	/**指派人联系方式*/
//	@Excel(name = "指派人联系方式", width = 15)
    @Schema(description = "指派人联系方式")
    private java.lang.String assignPhone;
	/**指派原因*/
//	@Excel(name = "指派原因", width = 15)
    @Schema(description = "指派原因")
    private java.lang.String assignReason;
	/**指派时间*/
//	@Excel(name = "指派时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "指派时间")
    private java.util.Date assignTime;
    /**流程状态(0：审批未通过 1：审批通过)*/
//    @Excel(name = "流程状态(0：审批未通过 1：审批通过)", width = 15)
    @Schema(description = "流程状态(0：审批未通过 1：审批通过)")
    private java.lang.String processState;
	/**创建人id*/
//	@Excel(name = "创建人id", width = 15)
    @Schema(description = "创建人id")
    private java.lang.Integer createId;
	/**创建人*/
    @Schema(description = "创建人")
    private java.lang.String createBy;
	/**创建人部门id*/
//	@Excel(name = "创建人部门id", width = 15)
    @Schema(description = "创建人部门id")
    private java.lang.Integer createDeptId;
	/**创建时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "创建时间")
    private java.util.Date createTime;
	/**更新人id*/
//	@Excel(name = "更新人id", width = 15)
    @Schema(description = "更新人id")
    private java.lang.Integer updateId;
	/**更新人*/
    @Schema(description = "更新人")
    private java.lang.String updateBy;
	/**更新时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "更新时间")
    private java.util.Date updateTime;
	/**删除状态 0 未删除 1 已删除*/
//	@Excel(name = "删除状态 0 未删除 1 已删除", width = 15)
    @Schema(description = "删除状态 0 未删除 1 已删除")
    @TableLogic
    private java.lang.String delFlag;
	/**备注*/
//	@Excel(name = "备注", width = 15)
    @Schema(description = "备注")
    private java.lang.String remark;

    /**维修地址*/
    @TableField(exist = false)
    private java.lang.String repairAddress;
    /**计划维修工期(天)*/
    @TableField(exist = false)
    private java.lang.Integer duration;
    /**维修原因*/
    @TableField(exist = false)
    private java.lang.String repairReason;
    /**计划维修内容*/
    @TableField(exist = false)
    private java.lang.String repairContent;

    /** 巡检轨迹上报 */
    @ExcelIgnore
    @TableField(exist = false)
    private List<InspectionTrajectory> trajectoryList;

    /** 附件列表 */
    @ExcelIgnore
    @TableField(exist = false)
    private List<TFiles> tFilesList;

    /** 巡检完成率（百分比值） */
    @TableField(exist = false)
    private String completionRate;

    /** 巡检总次数 */
    @TableField(exist = false)
    private Integer totalCount;

    /** 已完成次数 */
    @TableField(exist = false)
    private Integer completedCount;

    /** 巡检分析 月/日传参 */
    @TableField(exist = false)
    private Integer rangeType;

    /** 开始时间 */
    @TableField(exist = false)
    private Integer startTime;

    /** 结束时间 */
    @TableField(exist = false)
    private Integer endTime;

    /** 未完成数量 */
    @TableField(exist = false)
    private Integer uncompletedCount;

    /** 超时数量 */
    @TableField(exist = false)
    private Integer timeoutCount;

    /** 转工单数 */
    @TableField(exist = false)
    private Integer transferOrderCount;

    /** 总巡检时长（小时） */
    @TableField(exist = false)
    private BigDecimal totalInspectionHours;

    private String checkResult;
}
