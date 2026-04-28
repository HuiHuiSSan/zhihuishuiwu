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
 * @Description: 预算计划
 * @Author: jeecg-boot
 * @Date:   2025-07-30
 * @Version: V1.0
 */
@Data
@TableName("budget_plan")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="预算计划")
public class BudgetPlan implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private java.lang.String id;
	/**创建人*/
    @Schema(description = "创建人")
    private java.lang.String createBy;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建日期")
    private java.util.Date createTime;
	/**更新人*/
    @Schema(description = "更新人")
    private java.lang.String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新日期")
    private java.util.Date updateTime;
	/**所属部门*/
    @Schema(description = "所属部门")
    private java.lang.String sysOrgCode;
	/**预算计划类型*/
	@Excel(name = "预算计划类型", width = 15)
    @Schema(description = "预算计划类型")
    private java.lang.String budgetPlanType;
	/**预算计划总额*/
	@Excel(name = "预算计划总额", width = 15)
    @Schema(description = "预算计划总额")
    private java.math.BigDecimal budgetPlanTortal;
	/**总体预算*/
	@Excel(name = "总体预算", width = 15)
    @Schema(description = "总体预算")
    private java.math.BigDecimal totalPrice;
	/**项目编号*/
	@Excel(name = "项目编号", width = 15)
    @Schema(description = "项目编号")
    private java.lang.String projectCode;
    /**支付计划总额*/
    @Excel(name = "支付计划总额", width = 15)
    @Schema(description = "支付计划总额")
    private java.math.BigDecimal pocketExpense;
    private List<PricesPlan> pricesPlanList;
    private List<ActualSpend> actualSpends;
    private java.math.BigDecimal totalPrices;
    private java.math.BigDecimal totalActulSpend;
    private java.lang.String actualExpenditureId;
    private java.math.BigDecimal actulSpend;
    @TableField(exist = false)
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy")
    @DateTimeFormat(pattern="yyyy")
    @Schema(description = "年份")
    private java.util.Date years;
}
