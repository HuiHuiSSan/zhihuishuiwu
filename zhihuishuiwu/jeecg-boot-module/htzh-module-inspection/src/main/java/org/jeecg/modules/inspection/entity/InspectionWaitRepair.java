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
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 维修等待记录单
 * @Author: jeecg-boot
 * @Date:   2025-07-21
 * @Version: V1.0
 */
@Data
@TableName("inspection_wait_repair")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="维修等待记录单")
public class InspectionWaitRepair implements Serializable {
    private static final long serialVersionUID = 1L;

    /**主键id*/
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键id")
    private java.lang.String id;
    /**工程类型id*/
//	@Excel(name = "工程类型id", width = 15)
    @Schema(description = "工程类型id")
    private java.lang.String projectTypeId;
    /**工程类型名称*/
//    @Excel(name = "工程类型名称", width = 15)
    @Schema(description = "工程类型名称")
    private java.lang.String projectTypeName;
    /**所属工程id*/
//	@Excel(name = "所属工程id", width = 15)
    @Schema(description = "所属工程id")
    private java.lang.String projectId;
    /**所属工程*/
//    @Excel(name = "所属工程", width = 15)
    @Schema(description = "所属工程")
    private java.lang.String projectName;
    /**设备id*/
//	@Excel(name = "设备id", width = 15)
    @Schema(description = "设备id")
    private java.lang.String deviceId;
    /**设备名称*/
//    @Excel(name = "设备名称", width = 15)
    @Schema(description = "设备名称")
    private java.lang.String deviceName;
    /**维修状态*/
    @Excel(name = "维修状态", width = 15,dicCode = "repair_state")
    @Schema(description = "维修状态(0：待派单 1：已派单 2：已完结)")
    private java.lang.String repairState;
    /**任务来源*/
    @Excel(name = "任务来源", width = 15,dicCode = "task_source")
    @Schema(description = "任务来源")
    private java.lang.String taskSource;
    /**来源id*/
//	@Excel(name = "来源id", width = 15)
    @Schema(description = "来源id")
    private java.lang.String sourceId;
    /**来源编号*/
    @Excel(name = "来源编号", width = 15)
    @Schema(description = "来源编号")
    private java.lang.String sourceCode;
    /**来源名称*/
    @Excel(name = "来源名称", width = 15)
    @Schema(description = "来源名称")
    private java.lang.String sourceName;
    /**维修原因*/
    @Excel(name = "维修原因", width = 15)
    @Schema(description = "维修原因")
    private java.lang.String repairReason;
    /**计划维修内容*/
    @Excel(name = "计划维修内容", width = 15)
    @Schema(description = "计划维修内容")
    private java.lang.String repairContent;
    /**维修地址*/
    @Excel(name = "维修地址", width = 15)
    @Schema(description = "维修地址")
    private java.lang.String repairAddress;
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
    @Excel(name = "申请日期", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "申请日期")
    private java.util.Date applyDate;
    /**计划开始时间*/
    @Excel(name = "计划开始时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "计划开始时间")
    private java.util.Date planBeginTime;
    /**计划维修工期(天)*/
    @Excel(name = "计划维修工期(天)", width = 15)
    @Schema(description = "计划维修工期(天)")
    private java.lang.Integer duration;
    /**流程状态(0：审批未通过 1：审批通过)*/
//    @Excel(name = "流程状态(0：审批未通过 1：审批通过)", width = 15)
    @Schema(description = "流程状态(0：审批未通过 1：审批通过)")
    private java.lang.String processState;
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

    /**维修人id（多个用逗号分隔）*/
    @TableField(exist = false)
    private java.lang.String repairById;
    /**维修人（多个用逗号分隔）*/
    @TableField(exist = false)
    private java.lang.String repairBy;
    /**维修人电话（多个用逗号分隔）*/
    @TableField(exist = false)
    private java.lang.String repairByPhone;
    /**维修人部门id（多个用逗号分隔）*/
    @TableField(exist = false)
    private java.lang.String repairDeptId;
    /**维修人部门（多个用逗号分隔）*/
    @TableField(exist = false)
    private java.lang.String repairDept;

    /**指派人id*/
    @TableField(exist = false)
    private java.lang.String assignById;
    /**指派人*/
    @TableField(exist = false)
    private java.lang.String assignBy;
    /**指派人部门id*/
    @TableField(exist = false)
    private java.lang.String assignDeptId;
    /**指派人部门*/
    @TableField(exist = false)
    private java.lang.String assignDeptName;
    /**指派人联系方式*/
    @TableField(exist = false)
    private java.lang.String assignPhone;

    /** 维修人员列表（仅用于接收参数，不存储到数据库） */
    @TableField(exist = false)
    @Schema(description = "维修人员列表")
    private List<RepairPersonVO> inspectorList;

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

    /**
     * 维修人信息VO类
     */
    @Data
    public static class RepairPersonVO implements Serializable {
        private static final long serialVersionUID = 1L;

        @Schema(description = "维修人ID")
        private java.lang.String repairById;

        @Schema(description = "用户账号")
        private java.lang.String username;

        @Schema(description = "维修人姓名")
        private java.lang.String repairBy;

        @Schema(description = "维修人电话")
        private java.lang.String repairByPhone;

        @Schema(description = "维修人部门ID")
        private java.lang.String repairDeptId;

        @Schema(description = "维修人部门")
        private java.lang.String repairDept;
    }
}