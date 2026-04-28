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
 * @Description: 隐患台账
 * @Author: jeecg-boot
 * @Date:   2025-07-16
 * @Version: V1.0
 */
@Data
@TableName("inspection_pitfall_ledger")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="隐患台账")
public class InspectionPitfallLedger implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键id*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键id")
    private java.lang.String id;
	/**工程类型id*/
//	@Excel(name = "工程类型id", width = 15)
    @Schema(description = "工程类型id")
    private java.lang.String projectTypeId;
	/**工程类型名称*/
	@Excel(name = "工程类型名称", width = 15)
    @Schema(description = "工程类型名称")
    private java.lang.String projectTypeName;
	/**所属工程id*/
//	@Excel(name = "所属工程id", width = 15)
    @Schema(description = "所属工程id")
    private java.lang.String projectId;
	/**所属工程*/
	@Excel(name = "所属工程", width = 15)
    @Schema(description = "所属工程")
    private java.lang.String projectName;
	/**设备id*/
//	@Excel(name = "设备id", width = 15)
    @Schema(description = "设备id")
    private java.lang.String deviceId;
	/**设备名称*/
	@Excel(name = "设备名称", width = 15)
    @Schema(description = "设备名称")
    private java.lang.String deviceName;
	/**发现时间*/
	@Excel(name = "发现时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "发现时间")
    private java.util.Date discoveryTime;
	/**发现单位id*/
//	@Excel(name = "发现单位id", width = 15)
    @Schema(description = "发现单位id")
    private java.lang.String discoveryUnitId;
	/**发现单位*/
	@Excel(name = "发现单位", width = 15)
    @Schema(description = "发现单位")
    private java.lang.String discoveryUnitName;
	/**发现人员id*/
//	@Excel(name = "发现人员id", width = 15)
    @Schema(description = "发现人员id")
    private java.lang.String discoveryById;
	/**发现人员*/
	@Excel(name = "发现人员", width = 15)
    @Schema(description = "发现人员")
    private java.lang.String discoveryBy;
	/**隐患级别*/
	@Excel(name = "隐患级别", width = 15,dicCode = "pitfall_level")
    @Schema(description = "隐患级别")
    private java.lang.String pitfallLevel;
	/**隐患类型*/
	@Excel(name = "隐患类型", width = 15,dicCode = "pitfall_type")
    @Schema(description = "隐患类型")
    private java.lang.String pitfallType;
	/**隐患地点*/
	@Excel(name = "隐患地点", width = 15)
    @Schema(description = "隐患地点")
    private java.lang.String pitfallLocation;
	/**隐患描述*/
	@Excel(name = "隐患描述", width = 15)
    @Schema(description = "隐患描述")
    private java.lang.String pitfallDescribe;
	/**应急措施*/
	@Excel(name = "应急措施", width = 15)
    @Schema(description = "应急措施")
    private java.lang.String measure;
	/**状态(0：一般 1：紧急)*/
	@Excel(name = "状态", width = 15, replace = {"一般_0", "紧急_1"})
	@Schema(description = "状态(0：一般 1：紧急)，默认为一般")
	private java.lang.String urgencyStatus;
	/**隐患状态*/
	@Excel(name = "隐患状态", width = 15,replace = {"未处理_0","转维修_1","待整改_2"})
    @Schema(description = "隐患状态(0：未处理 1：转维修 2：待整改)")
    private java.lang.String pitfallState;
	/**处理状态*/
//	@Excel(name = "处理状态", width = 15)
    @Schema(description = "处理状态")
    private java.lang.String handleState;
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
    /**流程状态(0：审批未通过 1：审批通过)*/
//    @Excel(name = "流程状态(0：审批未通过 1：审批通过)", width = 15)
    @Schema(description = "流程状态(0：审批未通过 1：审批通过)")
    private java.lang.String processState;

    /**维修地址*/
    @TableField(exist = false)
    private java.lang.String repairAddress;
    /**计划维修工期(天)*/
    @TableField(exist = false)
    private java.lang.Integer duration;
    /**维修原因*/
    @TableField(exist = false)
    private java.lang.String repairReason;
    /**计划维修内容*/
    @TableField(exist = false)
    private java.lang.String repairContent;
}
