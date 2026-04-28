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
 * @Description: 排班管理子表
 * @Author: jeecg-boot
 * @Date:   2025-07-14
 * @Version: V1.0
 */
@Data
@TableName("inspection_scheduling_user")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="排班管理子表")
public class InspectionSchedulingUser implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private java.lang.String id;
	/**排班表id*/
	@Excel(name = "排班表id", width = 15)
    @Schema(description = "排班表id")
    private java.lang.String schedulingId;
	/**值班类型(1：0-12 2：12-24)*/
	@Excel(name = "值班类型(1：0-12 2：12-24)", width = 15)
    @Schema(description = "值班类型(1：0-12 2：12-24)")
    private java.lang.String dutyType;
	/**用户id*/
	@Excel(name = "用户id", width = 15)
    @Schema(description = "用户id")
    private java.lang.String userId;
	/**用户昵称*/
	@Excel(name = "用户昵称", width = 15)
    @Schema(description = "用户昵称")
    private java.lang.String userNickName;
	/**用户手机号*/
	@Excel(name = "用户手机号", width = 15)
    @Schema(description = "用户手机号")
    private java.lang.String userPhone;
	/**部门id*/
	@Excel(name = "部门id", width = 15)
    @Schema(description = "部门id")
    private java.lang.String deptId;
	/**部门名称*/
	@Excel(name = "部门名称", width = 15)
    @Schema(description = "部门名称")
    private java.lang.String deptName;
	/**上级id*/
	@Excel(name = "上级id", width = 15)
    @Schema(description = "上级id")
    private java.lang.String deptParentId;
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
}
