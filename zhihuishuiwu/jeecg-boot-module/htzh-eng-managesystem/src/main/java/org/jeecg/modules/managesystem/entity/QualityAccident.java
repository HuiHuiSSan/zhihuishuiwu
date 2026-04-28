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
 * @Description: 质量事故
 * @Author: jeecg-boot
 * @Date:   2025-08-01
 * @Version: V1.0
 */
@Data
@TableName("quality_accident")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="质量事故")
public class QualityAccident implements Serializable {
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
	/**项目编号*/
	@Excel(name = "项目编号", width = 15)
    @Schema(description = "项目编号")
    private java.lang.String projectId;
	/**事故报告*/
	@Excel(name = "事故报告", width = 15)
    @Schema(description = "事故报告")
    private java.lang.String accidentReport;
	/**调查方案*/
	@Excel(name = "调查方案", width = 15)
    @Schema(description = "调查方案")
    private java.lang.String surveyPlan;
	/**调查结果*/
	@Excel(name = "调查结果", width = 15)
    @Schema(description = "调查结果")
    private java.lang.String surveyResults;
	/**处理方案*/
	@Excel(name = "处理方案", width = 15)
    @Schema(description = "处理方案")
    private java.lang.String action;
    /**事故等级*/
    @Excel(name = "事故等级", width = 15)
    @Schema(description = "事故等级")
    @Dict(dicCode = "accident_level")
    private java.lang.String qualityAccidentLevel;

    @TableField(exist = false)
    private List<TFiles> filesList;
    @TableField(exist = false)
    private List<TFiles> imagesList;
}
