package org.jeecg.modules.inspection.entity;

import java.io.Serializable;
import java.util.List;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.jeecgframework.poi.excel.annotation.ExcelIgnore;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 排班管理
 * @Author: jeecg-boot
 * @Date:   2025-07-14
 * @Version: V1.0
 */
@Data
@TableName("inspection_scheduling")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="排班管理")
public class InspectionScheduling implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private java.lang.String id;
	/**用户id*/
	@Excel(name = "用户id", width = 15)
    @Schema(description = "用户id")
    private java.lang.String userId;
	/**用户名称*/
	@Excel(name = "用户名称", width = 15)
    @Schema(description = "用户名称")
    private java.lang.String userName;
	/**值班时间*/
	@Excel(name = "值班时间", width = 20, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "值班时间")
    private java.util.Date dutyTime;
	/**所属部门*/
    @Schema(description = "所属部门")
    private java.lang.String sysOrgCode;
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

    /** 排班管理-联系人子表 */
    @ExcelIgnore
    @TableField(exist = false)
    private List<InspectionSchedulingUser> userList;

    /**排班表id*/
    @ExcelIgnore
    @TableField(exist = false)
    private java.lang.String schedulingId;
    /**值班类型(1：0-12 2：12-24)*/
    @ExcelIgnore
    @TableField(exist = false)
    private java.lang.String dutyType;
    /**用户昵称*/
    @ExcelIgnore
    @TableField(exist = false)
    private java.lang.String userNickName;
    /**用户手机号*/
    @ExcelIgnore
    @TableField(exist = false)
    private java.lang.String userPhone;
    /**部门id*/
    @ExcelIgnore
    @TableField(exist = false)
    private java.lang.String deptId;
    /**部门名称*/
    @ExcelIgnore
    @TableField(exist = false)
    private java.lang.String deptName;
    /**上级id*/
    @ExcelIgnore
    @TableField(exist = false)
    private java.lang.String deptParentId;
}
