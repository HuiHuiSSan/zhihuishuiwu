package org.jeecg.modules.inspection.entity;

import java.io.Serializable;
import java.util.List;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.jeecgframework.poi.excel.annotation.ExcelIgnore;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 巡检打卡记录
 * @Author: jeecg-boot
 * @Date:   2025-07-23
 * @Version: V1.0
 */
@Data
@TableName("inspection_clock_in")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="巡检打卡记录")
public class InspectionClockIn implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键id*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键id")
    private java.lang.String id;
	/**任务id*/
	@Excel(name = "任务id", width = 15)
    @Schema(description = "任务id")
    private java.lang.Integer taskId;
	/**任务编号*/
	@Excel(name = "任务编号", width = 15)
    @Schema(description = "任务编号")
    private java.lang.String taskCode;
	/**巡检任务名称*/
	@Excel(name = "巡检任务名称", width = 15)
    @Schema(description = "巡检任务名称")
    private java.lang.String taskName;
	/**巡检人id*/
	@Excel(name = "巡检人id", width = 15)
    @Schema(description = "巡检人id")
    private java.lang.Integer inspectionId;
	/**巡检人名称*/
	@Excel(name = "巡检人名称", width = 15)
    @Schema(description = "巡检人名称")
    private java.lang.String inspectionBy;
	/**巡检人联系方式*/
	@Excel(name = "巡检人联系方式", width = 15)
    @Schema(description = "巡检人联系方式")
    private java.lang.String inspectionPhone;
	/**巡检人部门ID*/
	@Excel(name = "巡检人部门ID", width = 15)
    @Schema(description = "巡检人部门ID")
    private java.lang.Integer inspectionDeptId;
	/**巡检人部门名称*/
	@Excel(name = "巡检人部门名称", width = 15)
    @Schema(description = "巡检人部门名称")
    private java.lang.String inspectionDeptName;
	/**巡检点id*/
	@Excel(name = "巡检点id", width = 15)
    @Schema(description = "巡检点id")
    private java.lang.String dropId;
	/**巡检路线id*/
	@Excel(name = "巡检路线id", width = 15)
    @Schema(description = "巡检路线id")
    private java.lang.String routeId;
	/**打卡类型(0：巡检点 1：巡检路线)*/
	@Excel(name = "打卡类型(0：巡检点 1：巡检路线)", width = 15)
    @Schema(description = "打卡类型(0：巡检点 1：巡检路线)")
    private java.lang.String clockInType;
	/**打卡点名称*/
	@Excel(name = "打卡点名称", width = 15)
    @Schema(description = "打卡点名称")
    private java.lang.String clockInDrop;
	/**打卡点位置*/
	@Excel(name = "打卡点位置", width = 15)
    @Schema(description = "打卡点位置")
    private java.lang.String clockInLocation;
	/**经度*/
	@Excel(name = "经度", width = 15)
    @Schema(description = "经度")
    private java.lang.String longitude;
	/**纬度*/
	@Excel(name = "纬度", width = 15)
    @Schema(description = "纬度")
    private java.lang.String latitude;
	/**打卡时间*/
	@Excel(name = "打卡时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "打卡时间")
    private java.util.Date clockInTime;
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
}
