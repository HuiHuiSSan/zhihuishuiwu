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
 * @Description: 考核指标
 * @Author: jeecg-boot
 * @Date:   2025-07-23
 * @Version: V1.0
 */
@Data
@TableName("inspection_examine_target")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="考核指标")
public class InspectionExamineTarget implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键id*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键id")
    private java.lang.String id;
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
