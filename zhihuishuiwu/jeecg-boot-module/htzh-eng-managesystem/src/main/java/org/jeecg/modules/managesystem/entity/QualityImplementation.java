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
 * @Description: 质量计划
 * @Author: jeecg-boot
 * @Date:   2025-07-31
 * @Version: V1.0
 */
@Data
@TableName("quality_implementation")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="质量计划")
public class QualityImplementation implements Serializable {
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
    private java.lang.String projectNum;
	/**项目名称*/
	@Excel(name = "项目名称", width = 15)
    @Schema(description = "项目名称")
    private java.lang.String projectName;
	/**类型*/
	@Excel(name = "类型", width = 15, dicCode = "quality_type_code")
    @Schema(description = "类型")
    @Dict(dicCode = "quality_type_code")
    private java.lang.String qualityType;
    @Excel(name = "'质量计划'", width = 15)
    @Schema(description = "质量计划")
    private java.lang.String qualityPlan;
    @Excel(name = "'是否达标'", width = 15,dicCode = "is_standard_code")
    @Schema(description = "是否达标")
    @Dict(dicCode = "is_standard_code")
    private java.lang.String isStandard;
    @Excel(name = "'整改结果'", width = 15)
    @Schema(description = "整改结果")
    private java.lang.String rectificationResult;

    @TableField(exist = false)
    private List<TFiles> filesList;
    @TableField(exist = false)
    private List<TFiles> imagesList;
    @TableField(exist = false)
    private java.lang.String dictAcceptanceText;
}
