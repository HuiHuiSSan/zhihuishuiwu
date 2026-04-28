package org.jeecg.modules.inspection.entity;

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
import org.jeecgframework.poi.excel.annotation.ExcelIgnore;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 巡检项目子表
 * @Author: jeecg-boot
 * @Date:   2025-07-10
 * @Version: V1.0
 */
@Data
@TableName("inspection_drop_subtable")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="巡检项目子表")
public class InspectionDropSubtable implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键id*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键id")
    private java.lang.String id;
	/**巡查点编号*/
	@Excel(name = "巡查点编号", width = 15)
    @Schema(description = "巡查点编号")
    private java.lang.String dropCode;
	/**巡查点名称*/
	@Excel(name = "巡查点名称", width = 15)
    @Schema(description = "巡查点名称")
    private java.lang.String dropName;
	/**巡查点id*/
	@Excel(name = "巡查点id", width = 15)
    @Schema(description = "巡查点id")
    private java.lang.String dropId;
	/**设备id*/
	@Excel(name = "设备id", width = 15)
    @Schema(description = "设备id")
    private java.lang.String eqId;
	/**设备名称*/
	@Excel(name = "设备名称", width = 15)
    @Schema(description = "设备名称")
    private java.lang.String eqName;
	/**巡查项目*/
	@Excel(name = "巡查项目", width = 15)
    @Schema(description = "巡查项目")
    private java.lang.String patrolProject;
	/**创建人id*/
	@Excel(name = "创建人id", width = 15)
    @Schema(description = "创建人id")
    private java.lang.Integer createId;
	/**创建人*/
    @Schema(description = "创建人")
    private java.lang.String createBy;
	/**创建时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "创建时间")
    private java.util.Date createTime;
	/**更新人id*/
	@Excel(name = "更新人id", width = 15)
    @Schema(description = "更新人id")
    private java.lang.Integer updateId;
	/**更新人*/
    @Schema(description = "更新人")
    private java.lang.String updateBy;
	/**更新时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "更新时间")
    private java.util.Date updateTime;
	/**删除状态 0 未删除 1 已删除*/
	@Excel(name = "删除状态 0 未删除 1 已删除", width = 15)
    @Schema(description = "删除状态 0 未删除 1 已删除")
    @TableLogic
    private java.lang.String delFlag;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @Schema(description = "备注")
    private java.lang.String remark;
	/**创建人部门id*/
	@Excel(name = "创建人部门id", width = 15)
    @Schema(description = "创建人部门id")
    private java.lang.Integer createDeptId;

    /** 巡查点---巡查项目---巡检子项目 */
    @ExcelIgnore
    @TableField(exist = false)
    private List<InspectionDropProject> projectSubtableList;
}
