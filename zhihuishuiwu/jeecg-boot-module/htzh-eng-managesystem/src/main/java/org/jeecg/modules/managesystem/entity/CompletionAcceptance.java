package org.jeecg.modules.managesystem.entity;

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
 * @Description: 竣工验收
 * @Author: jeecg-boot
 * @Date:   2025-08-04
 * @Version: V1.0
 */
@Data
@TableName("completion_acceptance")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="竣工验收")
public class CompletionAcceptance implements Serializable {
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
    /**验收类型*/
    @Excel(name = "验收类型", width = 15, dicCode = "acceptance_type_code")
    @Dict(dicCode = "acceptance_type_code")
    @Schema(description = "验收类型")
    private java.lang.String acceptanceType;
    /**验收结果*/
    @Excel(name = "验收结果", width = 15, dicCode = "inspection_results_code")
    @Dict(dicCode = "inspection_results_code" )
    @Schema(description = "验收结果")
    private java.lang.String acceptanceResult;
	/**施工单位*/
	@Excel(name = "施工单位", width = 15)
    @Schema(description = "施工单位")
    private java.lang.String constructionUnit;
	/**验收单位*/
	@Excel(name = "验收单位", width = 15)
    @Schema(description = "验收单位")
    private java.lang.String acceptanceUnit;
	/**监理单位*/
	@Excel(name = "监理单位", width = 15)
    @Schema(description = "监理单位")
    private java.lang.String supervisionUnit;
	/**验收组名单*/
	@Excel(name = "验收组名单", width = 15)
    @Schema(description = "验收组名单")
    private java.lang.String acceptanceTeams;
	/**验收时间*/
	@Excel(name = "验收时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "验收时间")
    private java.util.Date acceptanceTime;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @Schema(description = "备注")
    private java.lang.String remark;

    @Schema(description = "项目编号")
    private java.lang.String projectCode;

}
