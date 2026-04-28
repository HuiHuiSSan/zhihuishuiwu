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
 * @Description: 竣工结算
 * @Author: jeecg-boot
 * @Date:   2025-08-04
 * @Version: V1.0
 */
@Data
@TableName("completion_settlement")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="竣工结算")
public class CompletionSettlement implements Serializable {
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
	/**结算管理小组*/
	@Excel(name = "结算管理小组", width = 15)
    @Schema(description = "结算管理小组")
    private java.lang.String settlementManagementTeam;
	/**开工时间*/
	@Excel(name = "开工时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "开工时间")
    private java.util.Date commencementTime;
	/**竣工时间*/
	@Excel(name = "竣工时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "竣工时间")
    private java.util.Date timeForCompletion;
	/**回款情况*/
	@Excel(name = "回款情况", width = 15)
    @Schema(description = "回款情况")
    private java.lang.String paymentStatus;
	/**结算状况描述*/
	@Excel(name = "结算状况描述", width = 15)
    @Schema(description = "结算状况描述")
    private java.lang.String settlementStatus;
	/**盈亏结论分析*/
	@Excel(name = "盈亏结论分析", width = 15)
    @Schema(description = "盈亏结论分析")
    private java.lang.String profitAndLoss;
    /**项目编号*/
    @Schema(description = "项目编号")
    private java.lang.String projectCode;
    /**项目名称*/
    @Schema(description = "项目名称")
    private java.lang.String plannedProjectName;
}
