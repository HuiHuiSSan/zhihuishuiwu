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
 * @Description: 维修工单
 * @Author: jeecg-boot
 * @Date:   2025-07-22
 * @Version: V1.0
 */
@Data
@TableName("inspection_repair_work_order")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="维修工单")
public class InspectionRepairWorkOrder implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键id*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键id")
    private java.lang.String id;
    /**工程类型id*/
//	@Excel(name = "工程类型id", width = 15)
    @Schema(description = "工程类型id")
    private java.lang.String projectTypeId;
    /** 序号（用于列表和导出） */
    @Excel(name = "序号", width = 8)
    @TableField(exist = false)
    private Integer serialNumber;
    /**工程类型名称*/
    @Excel(name = "工程类型名称", width = 15)
    @Schema(description = "工程类型名称")
    private java.lang.String projectTypeName;
    /**所属工程id*/
//	@Excel(name = "所属工程id", width = 15)
    @Schema(description = "所属工程id")
    private java.lang.String projectId;
    /**所属工程*/
    @Excel(name = "所属工程", width = 15)
    @Schema(description = "所属工程")
    private java.lang.String projectName;
    /**设备id*/
//	@Excel(name = "设备id", width = 15)
    @Schema(description = "设备id")
    private java.lang.String deviceId;
    /**设备名称*/
    @Excel(name = "设备名称", width = 15)
    @Schema(description = "设备名称")
    private java.lang.String deviceName;
	/**工单编号*/
	@Excel(name = "工单编号", width = 15)
    @Schema(description = "工单编号")
    private java.lang.String workOrderCode;
	/**工单状态(0：待维修 1：维修中 2已完成)*/
	@Excel(name = "工单状态", width = 15,replace = {"待维修_0","维修中_1","已完成_2"})
    @Schema(description = "工单状态(0：待维修 1：维修中 2已完成)")
    private java.lang.String workOrderState;
	/**任务来源*/
	@Excel(name = "任务来源", width = 15,dicCode = "task_source")
    @Schema(description = "任务来源")
    private java.lang.String taskSource;
	/**来源编号*/
	@Excel(name = "来源编号", width = 15)
    @Schema(description = "来源编号")
    private java.lang.String sourceCode;
	/**维修原因*/
	@Excel(name = "维修原因", width = 15)
    @Schema(description = "维修原因")
    private java.lang.String repairReason;
	/**维修地址*/
	@Excel(name = "维修地址", width = 15)
    @Schema(description = "维修地址")
    private java.lang.String repairAddress;
	/**计划维修工期(天)*/
	@Excel(name = "计划维修工期(天)", width = 15)
    @Schema(description = "计划维修工期(天)")
    private java.lang.Integer duration;
	/**计划开始时间*/
	@Excel(name = "计划开始时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "计划开始时间")
    private java.util.Date planBeginTime;
	/**实际开始时间*/
	@Excel(name = "实际开始时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "实际开始时间")
    private java.util.Date actualBeginTime;
	/**实际结束时间*/
	@Excel(name = "实际结束时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "实际结束时间")
    private java.util.Date actualEndTime;
	/**实际维修工期(天)*/
	@Excel(name = "实际维修工期(天)", width = 15)
    @Schema(description = "实际维修工期(天)")
    private java.math.BigDecimal actualDuration;
	/**申请人id*/
//	@Excel(name = "申请人id", width = 15)
    @Schema(description = "申请人id")
    private java.lang.String applyById;
	/**申请人*/
	@Excel(name = "申请人", width = 15)
    @Schema(description = "申请人")
    private java.lang.String applyBy;
	/**申请人电话*/
	@Excel(name = "申请人电话", width = 15)
    @Schema(description = "申请人电话")
    private java.lang.String applyPhone;
	/**申请部门id*/
//	@Excel(name = "申请部门id", width = 15)
    @Schema(description = "申请部门id")
    private java.lang.String applyDeptId;
	/**申请部门*/
	@Excel(name = "申请部门", width = 15)
    @Schema(description = "申请部门")
    private java.lang.String applyDeptName;
	/**申请日期*/
	@Excel(name = "申请日期", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "申请日期")
    private java.util.Date applyDate;
	/**指派人id*/
//	@Excel(name = "指派人id", width = 15)
    @Schema(description = "指派人id")
    private java.lang.String assignById;
	/**指派人*/
	@Excel(name = "指派人", width = 15)
    @Schema(description = "指派人")
    private java.lang.String assignBy;
	/**指派人部门id*/
//	@Excel(name = "指派人部门id", width = 15)
    @Schema(description = "指派人部门id")
    private java.lang.String assignDeptId;
	/**指派人部门*/
	@Excel(name = "指派人部门", width = 15)
    @Schema(description = "指派人部门")
    private java.lang.String assignDeptName;
	/**指派人联系方式*/
	@Excel(name = "指派人联系方式", width = 15)
    @Schema(description = "指派人联系方式")
    private java.lang.String assignPhone;
	/**指派时间*/
	@Excel(name = "指派时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "指派时间")
    private java.util.Date assignTime;
	/**维修人id*/
//	@Excel(name = "维修人id", width = 15)
    @Schema(description = "维修人id")
    private java.lang.String repairById;
	/**维修人*/
	@Excel(name = "维修人", width = 15)
    @Schema(description = "维修人")
    private java.lang.String repairBy;
	/**维修人电话*/
	@Excel(name = "维修人电话", width = 15)
    @Schema(description = "维修人电话")
    private java.lang.String repairByPhone;
	/**维修人部门id*/
//	@Excel(name = "维修人部门id", width = 15)
    @Schema(description = "维修人部门id")
    private java.lang.String repairDeptId;
	/**维修人部门*/
	@Excel(name = "维修人部门", width = 15)
    @Schema(description = "维修人部门")
    private java.lang.String repairDept;
	/**维修情况*/
	@Excel(name = "维修情况", width = 15)
    @Schema(description = "维修情况")
    private java.lang.String repairSituation;
    /**备注*/
    @Excel(name = "备注", width = 15)
    @Schema(description = "备注")
    private java.lang.String repairContent;
	/**创建人*/
    @Schema(description = "创建人")
    private java.lang.String createBy;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "创建日期")
    private java.util.Date createTime;
	/**更新人*/
    @Schema(description = "更新人")
    private java.lang.String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "更新日期")
    private java.util.Date updateTime;
	/**所属部门*/
    @Schema(description = "所属部门")
    private java.lang.String sysOrgCode;

    /** 维修前附件列表 */
    @ExcelIgnore
    @TableField(exist = false)
    private List<TFiles> frontFilesList;

    /** 维修后附件列表 */
    @ExcelIgnore
    @TableField(exist = false)
    private List<TFiles> backFilesList;

    /** 已完成数量 */
    @TableField(exist = false)
    private Integer completedCount;

    /** 未完成数量 */
    @TableField(exist = false)
    private Integer uncompletedCount;

    /** 超时任务数 */
    @TableField(exist = false)
    private Integer timeoutCount;

    /** 总维修时长(小时) */
    @TableField(exist = false)
    private BigDecimal totalRepairHours;

    /** 平均维修时长(小时) */
    @TableField(exist = false)
    private BigDecimal avgRepairHours;

    /** 完成率 */
    @TableField(exist = false)
    private String completionRate;

    /**流程状态(0：审批未通过 1：审批通过)*/
//    @Excel(name = "流程状态(0：审批未通过 1：审批通过)", width = 15)
    @Schema(description = "流程状态(0：审批未通过 1：审批通过)")
    private java.lang.String processState;

    /**客服工单id*/
    @Schema(description = "客服工单id")
    private java.lang.String workOrderId;
    /**客服工单类型状态*/
//	@Excel(name = "客服工单类型状态", width = 15)
    @Schema(description = "客服工单类型状态")
    private java.lang.String workOrderStatus;
    /**客服工单客户名称*/
    @Schema(description = "客服工单客户名称")
    private java.lang.String customerName;

    /** 客服工单图片附件列表 */
    @ExcelIgnore
    @TableField(exist = false)
    private List<TFiles> workOrderList;

    /** 客服工单录音列表 */
    @ExcelIgnore
    @TableField(exist = false)
    private List<TFiles> recordingList;
}
