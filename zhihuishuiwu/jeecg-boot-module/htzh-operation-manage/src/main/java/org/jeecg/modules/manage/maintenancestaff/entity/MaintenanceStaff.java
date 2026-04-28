package org.jeecg.modules.manage.maintenancestaff.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;

/**
 * @Description: 运维人员管理
 * @Author: jeecg-boot
 * @Date: 2025-10-30
 * @Version: V1.0
 */
@Data
@TableName("maintenance_staff")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description = "运维人员管理")
public class MaintenanceStaff implements Serializable {
    private static final long serialVersionUID = 1L;

    /**主键ID*/
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private String id;

    /**系统用户ID*/
    @Excel(name = "系统用户ID", width = 15)
    @Schema(description = "系统用户ID")
    private String userId;

    /**人员姓名*/
    @Excel(name = "人员姓名", width = 15)
    @Schema(description = "人员姓名")
    private String name;

    /**性别*/
    @Excel(name = "性别", width = 15, dicCode = "sex")
    @Dict(dicCode = "sex")
    @Schema(description = "性别")
    private String gender;

    /**手机号*/
    @Excel(name = "手机号", width = 15)
    @Schema(description = "手机号")
    private String phone;

    /**负责工程IDs（多个用逗号分隔）*/
    @Excel(name = "负责工程IDs", width = 15)
    @Schema(description = "负责工程IDs（多个用逗号分隔）")
    private String projectDeviceIds;

    /**创建人*/
    @Schema(description = "创建人")
    private String createBy;

    /**创建时间*/
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private java.util.Date createTime;

    /**更新人*/
    @Schema(description = "更新人")
    private String updateBy;

    /**更新时间*/
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间")
    private java.util.Date updateTime;
}

