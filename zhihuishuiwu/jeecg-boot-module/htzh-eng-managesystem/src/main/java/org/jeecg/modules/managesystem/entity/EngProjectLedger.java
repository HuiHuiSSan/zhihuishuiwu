package org.jeecg.modules.managesystem.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;
import java.util.List;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableLogic;
import org.jeecg.common.constant.ProvinceCityArea;
import org.jeecg.common.util.SpringContextUtils;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.jeecg.modules.managesystem.entity.XzqhManage;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 工程管理系统-计划项目台账
 * @Author: jeecg-boot
 * @Date:   2025-07-28
 * @Version: V1.0
 */
@Data
@TableName("eng_project_ledger")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="工程管理系统-计划项目台账")
public class EngProjectLedger implements Serializable {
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
	/**计划项目编号*/
	@Excel(name = "计划项目编号", width = 15)
    @Schema(description = "计划项目编号")
    private java.lang.String plannedProjectNum;
	/**计划项目名称*/
	@Excel(name = "计划项目名称", width = 15)
    @Schema(description = "计划项目名称")
    private java.lang.String plannedProjectName;
	/**项目归属地*/
	@Excel(name = "项目归属地", width = 15)
    @Schema(description = "项目归属地")
    private java.lang.String projectOwnership;
	/**计划日期*/
	@Excel(name = "计划日期", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "计划日期")
    private java.util.Date planDate;
	/**计划项目建设目标*/
	@Excel(name = "计划项目建设目标", width = 15)
    @Schema(description = "计划项目建设目标")
    private java.lang.String projectObjectives;
	/**计划建设内容*/
	@Excel(name = "计划建设内容", width = 15)
    @Schema(description = "计划建设内容")
    private java.lang.String constructionContent;
	/**投资计划*/
	@Excel(name = "投资计划", width = 15)
    @Schema(description = "投资计划")
    private java.lang.String lnvestmentPlan;
	/**操作人*/
	@Excel(name = "操作人", width = 15)
    @Schema(description = "操作人")
    private java.lang.String operaMan;
	/**审批状态*/
	@Excel(name = "状态", width = 15)
    @Schema(description = "状态")
    private java.lang.String approvalStatus;
	/**当前处理人*/
	@Excel(name = "当前处理人", width = 15)
    @Schema(description = "当前处理人")
    private java.lang.String currentProcessor;
	/**当前环节*/
	@Excel(name = "当前环节", width = 15)
    @Schema(description = "当前环节")
    private java.lang.String currentStage;
    /**当前环节*/
    @Excel(name = "审批状态", width = 15)
    @Schema(description = "审批状态")
    private java.lang.String processState;
    /**是否计划项目*/
    @Schema(description = "是否计划项目")
    private java.lang.String planLogo;

}
