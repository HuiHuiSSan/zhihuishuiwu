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
 * @Description: 工程招投标管理
 * @Author: jeecg-boot
 * @Date:   2025-07-30
 * @Version: V1.0
 */
@Data
@TableName("bidding_management")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="工程招投标管理")
public class BiddingManagement implements Serializable {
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
	/**投资预算*/
	@Excel(name = "投资预算", width = 15)
    @Schema(description = "投资预算")
    private java.math.BigDecimal investmentBudget;
	/**建设类型*/
	@Excel(name = "建设类型", width = 15)
    @Schema(description = "建设类型")
    private java.lang.String constructType;
	/**建设范围*/
	@Excel(name = "建设范围", width = 15)
    @Schema(description = "建设范围")
    private java.lang.String constructRange;
	/**预计招标时间*/
	@Excel(name = "预计招标时间", width = 15)
    @Schema(description = "预计招标时间")
    private java.lang.String biddingTime;
	/**招标代理机构*/
	@Excel(name = "招标代理机构", width = 15)
    @Schema(description = "招标代理机构")
    private java.lang.String agency;
	/**中标单位名称*/
	@Excel(name = "中标单位名称", width = 15)
    @Schema(description = "中标单位名称")
    private java.lang.String winningBidder;
	/**中标单位联系人*/
	@Excel(name = "中标单位联系人", width = 15)
    @Schema(description = "中标单位联系人")
    private java.lang.String winningBidderPerson;
	/**中标金额*/
	@Excel(name = "中标金额", width = 15)
    @Schema(description = "中标金额")
    private java.math.BigDecimal winningBidAmount;
    /**项目名称*/
    @Excel(name = "项目名称", width = 15)
    @Schema(description = "项目名称")
    private java.lang.String plannedProjectName;

    @TableField(exist = false)
    private java.lang.String plannedProjectNum;
}
