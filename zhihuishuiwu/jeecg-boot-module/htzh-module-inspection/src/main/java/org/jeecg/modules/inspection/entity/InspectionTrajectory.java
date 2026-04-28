package org.jeecg.modules.inspection.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableLogic;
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
 * @Description: 巡检轨迹上报
 * @Author: jeecg-boot
 * @Date:   2025-07-23
 * @Version: V1.0
 */
@Data
@TableName("inspection_trajectory")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="巡检轨迹上报")
public class InspectionTrajectory implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键id*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键id")
    private java.lang.String id;
	/**任务id*/
	@Excel(name = "任务id", width = 15)
    @Schema(description = "任务id")
    private java.lang.String taskId;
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
    private java.lang.String inspectionId;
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
    private java.lang.String inspectionDeptId;
	/**巡检人部门名称*/
	@Excel(name = "巡检人部门名称", width = 15)
    @Schema(description = "巡检人部门名称")
    private java.lang.String inspectionDeptName;
	/**经度*/
	@Excel(name = "经度", width = 15)
    @Schema(description = "经度")
    private java.lang.String longitude;
	/**纬度*/
	@Excel(name = "纬度", width = 15)
    @Schema(description = "纬度")
    private java.lang.String latitude;
	/**上报时间*/
	@Excel(name = "上报时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "上报时间")
    private java.util.Date reportTime;
	/**里程(m)*/
	@Excel(name = "里程(m)", width = 15)
    @Schema(description = "里程(m)")
    private java.math.BigDecimal mileage;
	/**在线时长(h)*/
	@Excel(name = "在线时长(h)", width = 15)
    @Schema(description = "在线时长(h)")
    private java.math.BigDecimal onlineDuration;
	/**信号来源*/
	@Excel(name = "信号来源", width = 15)
    @Schema(description = "信号来源")
    private java.lang.String signalSource;
	/**速度*/
	@Excel(name = "速度", width = 15)
    @Schema(description = "速度")
    private java.math.BigDecimal speed;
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
