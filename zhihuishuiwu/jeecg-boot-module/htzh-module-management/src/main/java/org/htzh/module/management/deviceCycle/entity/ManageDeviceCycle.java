package org.htzh.module.management.deviceCycle.entity;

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
 * @Description: 设备周期管理
 * @Author: jeecg-boot
 * @Date:   2025-07-09
 * @Version: V1.0
 */
@Data
@TableName("manage_device_cycle")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="设备周期管理")
public class ManageDeviceCycle implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键ID*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private java.lang.String id;
	/**设备编号*/
	@Excel(name = "设备编号", width = 15)
    @Schema(description = "设备编号")
    private java.lang.String code;
	/**关联设备表的主键*/
	@Excel(name = "关联设备表的主键", width = 15)
    @Schema(description = "关联设备表的主键")
    private java.lang.String madeId;
	/**周期类型，如：日、周、月、季、年*/
	@Excel(name = "周期类型，如：日、周、月、季、年", width = 15, dicCode = "equipment_cycle_type")
	@Dict(dicCode = "equipment_cycle_type")
    @Schema(description = "周期类型，如：日、周、月、季、年")
    private java.lang.String cycleType;
	/**操作执行时间*/
	@Excel(name = "操作执行时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "操作执行时间")
    private java.util.Date operationTime;
	/**备注信息*/
	@Excel(name = "备注信息", width = 15)
    @Schema(description = "备注信息")
    private java.lang.String remark;
	/**创建人姓名*/
    @Schema(description = "创建人姓名")
    private java.lang.String createBy;
	/**创建时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private java.util.Date createTime;
	/**最后更新人姓名*/
    @Schema(description = "最后更新人姓名")
    private java.lang.String updateBy;
	/**最后更新时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "最后更新时间")
    private java.util.Date updateTime;
}
