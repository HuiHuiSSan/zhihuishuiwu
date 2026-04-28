package org.jeecg.modules.inspection.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;
import java.util.List;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonProperty;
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
 * @Description: 维修申请
 * @Author: jeecg-boot
 * @Date:   2025-07-21
 * @Version: V1.0
 */
@Data
@TableName("inspection_repair_apply")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="维修申请")
public class InspectionRepairApply implements Serializable {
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
	/**申请部门id*/
//	@Excel(name = "申请部门id", width = 15)
    @Schema(description = "申请部门id")
    private java.lang.String applyDeptId;
	/**申请部门*/
	@Excel(name = "申请部门", width = 15)
    @Schema(description = "申请部门")
    private java.lang.String applyDeptName;
	/**申请人id*/
//	@Excel(name = "申请人id", width = 15)
    @Schema(description = "申请人id")
    private java.lang.String applicantId;
	/**申请人*/
	@Excel(name = "申请人", width = 15)
    @Schema(description = "申请人")
    private java.lang.String applicant;
    /**申请人电话*/
    @Excel(name = "申请人电话", width = 15)
    @Schema(description = "申请人电话")
    private java.lang.String applyPhone;
	/**申请日期*/
	@Excel(name = "申请日期", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "申请日期")
    private java.util.Date applyDate;
	/**现场负责人*/
	@Excel(name = "现场负责人", width = 15)
    @Schema(description = "现场负责人")
    private java.lang.String sceneHead;
	/**维修地点*/
	@Excel(name = "维修地点", width = 15)
    @Schema(description = "维修地点")
    private java.lang.String repairLocation;
	/**计划维修工期(天)*/
	@Excel(name = "计划维修工期(天)", width = 15)
    @Schema(description = "计划维修工期(天)")
    private java.lang.Integer repairPeriod;
	/**缓急程度*/
	@Excel(name = "缓急程度", width = 15)
    @Schema(description = "缓急程度")
    private java.lang.String degree;
    /**维修原因*/
    @Excel(name = "维修原因", width = 15)
    @Schema(description = "维修原因")
    private java.lang.String repairReason;

	/**维修要求及建议*/
	@Excel(name = "维修要求及建议", width = 15)
    @Schema(description = "维修要求及建议")
    private java.lang.String suggestion;
    /**备注*/
    @Excel(name = "备注", width = 15)
    @Schema(description = "备注")
    private java.lang.String repairContent;
	/**申请部门负责人id*/
//	@Excel(name = "申请部门负责人id", width = 15)
    @Schema(description = "申请部门负责人id")
    private java.lang.String applyDeptHeadId;
	/**申请部门负责人*/
//	@Excel(name = "申请部门负责人", width = 15)
    @Schema(description = "申请部门负责人")
    private java.lang.String applyDeptHead;
	/**申请部门负责人处理意见*/
//	@Excel(name = "申请部门负责人处理意见", width = 15)
    @Schema(description = "申请部门负责人处理意见")
    private java.lang.String applyDeptHeadOpinion;
	/**申请部门分管领导id*/
//	@Excel(name = "申请部门分管领导id", width = 15)
    @Schema(description = "申请部门分管领导id")
    private java.lang.String applyLeaderId;
	/**申请部门分管领导*/
//	@Excel(name = "申请部门分管领导", width = 15)
    @Schema(description = "申请部门分管领导")
    private java.lang.String applyLeader;
	/**申请部门分管领导意见*/
//	@Excel(name = "申请部门分管领导意见", width = 15)
    @Schema(description = "申请部门分管领导意见")
    private java.lang.String applyLeaderOpinion;
	/**派修部门负责人id*/
//	@Excel(name = "派修部门负责人id", width = 15)
    @Schema(description = "派修部门负责人id")
    private java.lang.String repairDeptHeadId;
	/**派修部门负责人*/
//	@Excel(name = "派修部门负责人", width = 15)
    @Schema(description = "派修部门负责人")
    private java.lang.String repairDeptHead;
	/**派修部门负责人处理意见*/
//	@Excel(name = "派修部门负责人处理意见", width = 15)
    @Schema(description = "派修部门负责人处理意见")
    private java.lang.String repairDeptHeadOpinion;
	/**派修部门分管领导id*/
//	@Excel(name = "派修部门分管领导id", width = 15)
    @Schema(description = "派修部门分管领导id")
    private java.lang.String repairLeaderId;
	/**派修部门分管领导*/
//	@Excel(name = "派修部门分管领导", width = 15)
    @Schema(description = "派修部门分管领导")
    private java.lang.String repairLeader;
	/**派修部门分管领导意见*/
//	@Excel(name = "派修部门分管领导意见", width = 15)
    @Schema(description = "派修部门分管领导意见")
    private java.lang.String repairLeaderOpinion;
	/**经营管理id*/
//	@Excel(name = "经营管理id", width = 15)
    @Schema(description = "经营管理id")
    private java.lang.String operateManageId;
	/**经营管理*/
//	@Excel(name = "经营管理", width = 15)
    @Schema(description = "经营管理")
    private java.lang.String operateManage;
	/**经营管理意见*/
//	@Excel(name = "经营管理意见", width = 15)
    @Schema(description = "经营管理意见")
    private java.lang.String operateManageOpinion;
	/**财务分管领导id*/
//	@Excel(name = "财务分管领导id", width = 15)
    @Schema(description = "财务分管领导id")
    private java.lang.String financeLeaderId;
	/**财务分管领导*/
//	@Excel(name = "财务分管领导", width = 15)
    @Schema(description = "财务分管领导")
    private java.lang.String financeLeader;
	/**财务分管领导意见*/
//	@Excel(name = "财务分管领导意见", width = 15)
    @Schema(description = "财务分管领导意见")
    private java.lang.String financeLeaderOpinion;
	/**主管领导id*/
//	@Excel(name = "主管领导id", width = 15)
    @Schema(description = "主管领导id")
    private java.lang.String managerLeaderId;
	/**主管领导*/
//	@Excel(name = "主管领导", width = 15)
    @Schema(description = "主管领导")
    private java.lang.String managerLeader;
	/**主管领导意见*/
//	@Excel(name = "主管领导意见", width = 15)
    @Schema(description = "主管领导意见")
    private java.lang.String managerLeaderOpinion;
	/**申请状态(0:待审核 1:审核中 2:已完成)*/
//	@Excel(name = "申请状态(0:待审核 1:审核中 2:已完成)", width = 15)
    @Schema(description = "申请状态(0:待审核 1:审核中 2:已完成 3:转维修)")
    private java.lang.String applyState;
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
    /** 附件列表 */
    @ExcelIgnore
    @TableField(exist = false)
    @JsonProperty("tFilesList")  // 添加这行注解
    private List<TFiles> tFilesList;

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
}
