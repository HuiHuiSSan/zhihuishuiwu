package org.jeecg.modules.inspection.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;
import java.util.List;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonInclude;
import org.jeecg.common.constant.ProvinceCityArea;
import org.jeecg.common.util.SpringContextUtils;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.jeecgframework.poi.excel.annotation.ExcelIgnore;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import javax.persistence.Column;

/**
 * @Description: 巡检任务模版
 * @Author: jeecg-boot
 * @Date:   2025-07-14
 * @Version: V1.0
 */
@Data
@TableName("inspection_task_template")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="巡检任务模版")
public class InspectionTaskTemplate implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键id*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键id")
    private java.lang.String id;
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
//    @Schema(description = "巡检方式（1：巡检点巡查 2：巡检路线巡查）")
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
	/**任务类型（1：日常 2：临时）*/
	@Excel(name = "任务类型", width = 15, replace = { "日常_1", "临时_2" })
    @Schema(description = "任务类型（1：日常 2：临时）")
    private java.lang.String taskType;
	/**巡检周期*/
	@Excel(name = "巡检周期", width = 15)
    @Schema(description = "巡检周期")
    @TableField(value = "inspection_cycle", updateStrategy = FieldStrategy.IGNORED) // 关键修改
    private java.lang.Long inspectionCycle;
    /**巡检周期单位*/
    @Excel(name = "巡检周期单位", width = 15,dicCode = "cycle_unit")
    @Schema(description = "巡检周期单位")
    @TableField(value = "cycle_unit", updateStrategy = FieldStrategy.IGNORED) // 关键修改
    private java.lang.String cycleUnit;
	/**用户ID*/
//	@Excel(name = "用户ID", width = 15)
    @Schema(description = "用户ID")
    private java.lang.String userId;
	/**部门ID*/
//	@Excel(name = "部门ID", width = 15)
    @Schema(description = "部门ID")
    private java.lang.String deptId;
	/**用户账号*/
//	@Excel(name = "用户账号", width = 15)
    @Schema(description = "用户账号")
    private java.lang.String userName;
	/**巡检人*/
	@Excel(name = "巡检人", width = 15)
    @Schema(description = "巡检人")
    private java.lang.String nickName;
    /**巡检人联系方式*/
    @Excel(name = "巡检人联系方式", width = 15)
    @Schema(description = "巡检人联系方式")
    private java.lang.String userPhone;
	/**预计巡检时长*/
	@Excel(name = "预计巡检时长", width = 15)
    @Schema(description = "预计巡检时长")
    private java.lang.Integer expectedInspectionDuration;
	/**计划开始时间*/
	@Excel(name = "计划开始时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "计划开始时间")
    private java.util.Date beginTime;
	/**巡检任务名称*/
	@Excel(name = "巡检任务名称", width = 15)
    @Schema(description = "巡检任务名称")
    private java.lang.String taskName;
	/**状态(0：未下发 1：已下发)*/
	@Excel(name = "状态", width = 15,dicCode = "task_state")
    @Schema(description = "状态(0：未下发 1：已下发)")
    private java.lang.String taskState;
	/**部门名称*/
//	@Excel(name = "部门名称", width = 15)
    @Schema(description = "部门名称")
    private java.lang.String deptName;
	/**预计结束时间*/
	@Excel(name = "预计结束时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "预计结束时间")
    private java.util.Date endTime;
	/**是否启用(0：禁用 1：启用)*/
//	@Excel(name = "是否启用(0：禁用 1：启用)", width = 15)
    @Schema(description = "是否启用(0：禁用 1：启用)")
    private java.lang.String isEnable;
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

    /** 巡查人员list - 新增字段，只用于接收前端参数，不存储到数据库 */
    @ExcelIgnore
    @TableField(exist = false)
    @Schema(description = "巡查人员列表（仅用于接收参数）")
    private List<InspectorVO> inspectorList;

    /**
     * 巡检人信息VO类
     */
    @Data
    public static class InspectorVO implements Serializable {
        private static final long serialVersionUID = 1L;

        @Schema(description = "用户ID")
        private java.lang.String userId;

        @Schema(description = "部门ID")
        private java.lang.String deptId;

        @Schema(description = "用户账号")
        private java.lang.String userName;

        @Schema(description = "巡检人")
        private java.lang.String nickName;

        @Schema(description = "巡检人联系方式")
        private java.lang.String userPhone;
    }
}
