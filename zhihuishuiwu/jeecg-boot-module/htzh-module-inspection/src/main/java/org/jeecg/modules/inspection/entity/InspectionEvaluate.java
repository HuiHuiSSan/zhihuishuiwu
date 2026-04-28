package org.jeecg.modules.inspection.entity;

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
 * @Description: 系统/人工评价
 * @Author: jeecg-boot
 * @Date:   2025-07-23
 * @Version: V1.0
 */
@Data
@TableName("inspection_evaluate")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="系统/人工评价")
public class InspectionEvaluate implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键id*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键id")
    private java.lang.String id;
	/**任务id*/
	@Excel(name = "任务id", width = 15)
//    @Schema(description = "任务id")
    private java.lang.String taskId;
	/**任务编码*/
	@Excel(name = "任务编码", width = 15)
    @Schema(description = "任务编码")
    private java.lang.String taskCode;
	/**任务来源*/
	@Excel(name = "任务来源", width = 15)
    @Schema(description = "任务来源")
    private java.lang.String taskSource;
	/**执行人id*/
//	@Excel(name = "执行人id", width = 15)
    @Schema(description = "执行人id")
    private java.lang.String executeId;
	/**执行人名称*/
	@Excel(name = "执行人名称", width = 15)
    @Schema(description = "执行人名称")
    private java.lang.String executeBy;
	/**执行人联系方式*/
	@Excel(name = "执行人联系方式", width = 15)
    @Schema(description = "执行人联系方式")
    private java.lang.String executePhone;
	/**执行人部门id*/
//	@Excel(name = "执行人部门id", width = 15)
    @Schema(description = "执行人部门id")
    private java.lang.String executeDeptId;
	/**执行人部门名称*/
	@Excel(name = "执行人部门名称", width = 15)
    @Schema(description = "执行人部门名称")
    private java.lang.String executeDeptName;
	/**指标id*/
//	@Excel(name = "指标id", width = 15)
    @Schema(description = "指标id")
    private java.lang.String targetId;
	/**指标名称*/
	@Excel(name = "指标名称", width = 15,dicCode = "target_name")
    @Schema(description = "指标名称")
    private java.lang.String targetName;
	/**指标类型*/
	@Excel(name = "指标类型", width = 15)
    @Schema(description = "指标类型")
    private java.lang.String targetType;
	/**考核标准*/
	@Excel(name = "考核标准", width = 15,dicCode = "examine_standard")
    @Schema(description = "考核标准")
    private java.lang.String examineStandard;
	/**考核时间*/
	@Excel(name = "考核时间", width = 15)
    @Schema(description = "考核时间")
    private java.lang.Integer examineHour;
	/**分值*/
	@Excel(name = "分值", width = 15)
    @Schema(description = "分值")
    private BigDecimal scoreValue;
    /**实际得分*/
    @Excel(name = "实际得分", width = 15)
    @Schema(description = "实际得分")
    private BigDecimal actualScore;
	/**得分时间*/
	@Excel(name = "得分时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "得分时间")
    private java.util.Date scoreTime;
	/**评价类型(0：系统 1：人工)*/
//	@Excel(name = "评价类型(0：系统 1：人工)", width = 15)
    @Schema(description = "评价类型(0：系统 1：人工)")
    private java.lang.String evaluateType;
	/**赋分人id*/
//	@Excel(name = "赋分人id", width = 15)
    @Schema(description = "赋分人id")
    private java.lang.String evaluateById;
	/**赋分人*/
	@Excel(name = "赋分人", width = 15)
    @Schema(description = "赋分人")
    private java.lang.String evaluateBy;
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

    //系统评价得分
    @TableField(exist = false)
    private java.lang.String sys;

    //人工评价得分
    @TableField(exist = false)
    private java.lang.String artificial;

    //总分
    @TableField(exist = false)
    private java.lang.String sum;

    //得分月份
    @TableField(exist = false)
    private java.lang.String month;
}
