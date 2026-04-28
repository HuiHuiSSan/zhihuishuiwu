package org.jeecg.modules.managesystem.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;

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
 * @Description: 支付计划子表
 * @Author: jeecg-boot
 * @Date:   2025-08-14
 * @Version: V1.0
 */
@Data
@TableName("actual_spend")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="支付计划子表")
public class ActualSpend implements Serializable {
    private static final long serialVersionUID = 1L;

	/**id*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "id")
    private java.lang.String id;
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
	/**关联支付计划表id*/
	@Excel(name = "关联支付计划表id", width = 15)
    @Schema(description = "关联预算计划表id")
    private java.lang.String actualExpenditureId;
	/**实际花费*/
	@Excel(name = "实际花费", width = 15)
    @Schema(description = "实际花费")
    private java.math.BigDecimal actulSpend;
	/**年*/
	@Excel(name = "年", width = 15, format = "yyyy")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy")
    @DateTimeFormat(pattern="yyyy")
    @Schema(description = "年")
    private java.util.Date years;
	/**月*/
	@Excel(name = "月", width = 15)
    @Schema(description = "月")
    private java.lang.String months;
    /**季度*/
    @Excel(name = "季度", width = 15)
    @Schema(description = "季度")
    private java.lang.String quarter;
    /**年*/
    @Excel(name = "年", width = 15, format = "yyyy")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy")
    @DateTimeFormat(pattern="yyyy")
    @Schema(description = "年")
    @TableField(exist = false)
    private java.util.Date year;
    @TableField(exist = false)
    private java.lang.String plannedProjectName;
    @TableField(exist = false)
    private java.math.BigDecimal janTotalActulSpend;
    @TableField(exist = false)
    private java.math.BigDecimal febTotalActulSpend;
    @TableField(exist = false)
    private java.math.BigDecimal marTotalActulSpend;
    @TableField(exist = false)
    private java.math.BigDecimal aprTotalActulSpend;
    @TableField(exist = false)
    private java.math.BigDecimal mayTotalActulSpend;
    @TableField(exist = false)
    private java.math.BigDecimal junTotalActulSpend;
    @TableField(exist = false)
    private java.math.BigDecimal julTotalActulSpend;
    @TableField(exist = false)
    private java.math.BigDecimal augTotalActulSpend;
    @TableField(exist = false)
    private java.math.BigDecimal sepTotalActulSpend;
    @TableField(exist = false)
    private java.math.BigDecimal octTotalActulSpend;
    @TableField(exist = false)
    private java.math.BigDecimal novTotalActulSpend;
    @TableField(exist = false)
    private java.math.BigDecimal decTotalActulSpend;

    //季度支付合计
    @TableField(exist = false)
    private java.math.BigDecimal totalActulSpend;
    @TableField(exist = false)
    private java.math.BigDecimal totalActulSpendQ;
    @TableField(exist = false)
    private java.math.BigDecimal q1ActulSpend;
    @TableField(exist = false)
    private java.math.BigDecimal q2ActulSpend;
    @TableField(exist = false)
    private java.math.BigDecimal q3ActulSpend;
    @TableField(exist = false)
    private java.math.BigDecimal q4ActulSpend;
    @TableField(exist = false)
    private java.lang.String projectCode;
}
