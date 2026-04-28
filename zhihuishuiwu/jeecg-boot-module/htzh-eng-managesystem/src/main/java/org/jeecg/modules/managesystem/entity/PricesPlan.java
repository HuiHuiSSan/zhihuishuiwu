package org.jeecg.modules.managesystem.entity;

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
 * @Description: 预算计划子表
 * @Author: jeecg-boot
 * @Date:   2025-08-08
 * @Version: V1.0
 */
@Data
@TableName("prices_plan")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="预算计划子表")
public class PricesPlan implements Serializable {
    private static final long serialVersionUID = 1L;

	/**预算计划*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "预算计划")
    private java.lang.String id;
	/**年份*/
	@Excel(name = "年份", width = 15, format = "yyyy")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy")
    @DateTimeFormat(pattern="yyyy")
    @Schema(description = "年份")
    private java.util.Date years;
	/**月份*/
	@Excel(name = "月份", width = 15)
    @Schema(description = "月份")
    private java.lang.String months;
	/**预算*/
	@Excel(name = "预算", width = 15)
    @Schema(description = "预算")
    private java.math.BigDecimal prices;
	/**关联表budget_plan的id*/
	@Excel(name = "关联表budget_plan的id", width = 15)
    @Schema(description = "关联表budget_plan的id")
    private java.lang.String budgetPlanId;

    /**季度*/
    @Excel(name = "季度", width = 15)
    @Schema(description = "季度")
    private java.lang.String quarter;


//    @JsonFormat(timezone = "GMT+8",pattern = "yyyy")
//    @DateTimeFormat(pattern="yyyy")
//    private java.util.Date year;
    /**年份*/
    @Excel(name = "年份", width = 15, format = "yyyy")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "年份")
    @TableField(exist = false)
    private java.util.Date year;
    //项目名称
    @TableField(exist = false)
    private java.lang.String plannedProjectName;

    //一月
    @TableField(exist = false)
    private java.math.BigDecimal janBudget;

    //二月
    @TableField(exist = false)
    private java.math.BigDecimal febBudget;

    //三月
    @TableField(exist = false)
    private java.math.BigDecimal marBudget;

    //四月
    @TableField(exist = false)
    private java.math.BigDecimal aprBudget;

    //五月
    @TableField(exist = false)
    private java.math.BigDecimal mayBudget;

    //六月
    @TableField(exist = false)
    private java.math.BigDecimal junBudget;

    //七月
    @TableField(exist = false)
    private java.math.BigDecimal julBudget;

    //八月
    @TableField(exist = false)
    private java.math.BigDecimal augBudget;

    //九月
    @TableField(exist = false)
    private java.math.BigDecimal sepBudget;

    //十月
    @TableField(exist = false)
    private java.math.BigDecimal octBudget;

    //十一月
    @TableField(exist = false)
    private java.math.BigDecimal novBudget;

    //十二月
    @TableField(exist = false)
    private java.math.BigDecimal decBudget;

    //月度预算合计
    @TableField(exist = false)
    private java.math.BigDecimal totalBudget;
    //季度预算合计
    @TableField(exist = false)
    private java.math.BigDecimal totalPrices;

    //一季度
    @TableField(exist = false)
    private java.math.BigDecimal q1ActulApend;
    //二季度
    @TableField(exist = false)
    private java.math.BigDecimal q2ActulSpend;
    //三季度
    @TableField(exist = false)
    private java.math.BigDecimal q3ActulSpend;
    //四季度
    @TableField(exist = false)
    private java.math.BigDecimal q4ActulSpend;

    //一季度
    @TableField(exist = false)
    private java.math.BigDecimal q1TotalPrices;
    //二季度
    @TableField(exist = false)
    private java.math.BigDecimal q2TotalPrices;
    //三季度
    @TableField(exist = false)
    private java.math.BigDecimal q3TotalPrices;
    //四季度
    @TableField(exist = false)
    private java.math.BigDecimal q4TotalPrices;
    @TableField(exist = false)
    private java.lang.String projectCode;
}
