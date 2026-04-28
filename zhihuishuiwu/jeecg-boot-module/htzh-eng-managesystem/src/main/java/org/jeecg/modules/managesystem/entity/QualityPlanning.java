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
 * @Description: 质量策划
 * @Author: jeecg-boot
 * @Date:   2025-07-31
 * @Version: V1.0
 */
@Data
@TableName("quality_planning")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="质量策划")
public class QualityPlanning implements Serializable {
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
    private java.lang.String projectCode;
	/**项目来源*/
	@Excel(name = "项目来源", width = 15)
    @Schema(description = "项目来源")
    private java.lang.String projectResource;
	/**项目类别*/
	@Excel(name = "项目类别", width = 15, dicCode = "project_category")
    @Schema(description = "项目类别")
    @Dict(dicCode = "project_category")
    private java.lang.String projectType;
	/**建设方式*/
	@Excel(name = "建设方式", width = 15)
    @Schema(description = "建设方式")
    private java.lang.String constructionMethod;
	/**经费来源*/
	@Excel(name = "经费来源", width = 15)
    @Schema(description = "经费来源")
    private java.lang.String sourceFunding;
	/**项目名称*/
	@Excel(name = "项目名称", width = 15)
    @Schema(description = "项目名称")
    private java.lang.String projectName;
	/**年份*/
	@Excel(name = "年份", width = 15, format = "yyyy")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy")
    @DateTimeFormat(pattern="yyyy")
    @Schema(description = "年份")
    private java.util.Date years;

    @Schema(description = "策划图片")
    @TableField(exist = false)
    private List<TFiles> imagesList;
    @Schema(description = "策划附件")
    @TableField(exist = false)
    private List<TFiles> filesList;
}
