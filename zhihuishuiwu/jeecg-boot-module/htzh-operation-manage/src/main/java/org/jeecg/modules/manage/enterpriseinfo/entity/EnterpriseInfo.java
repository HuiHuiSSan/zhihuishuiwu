package org.jeecg.modules.manage.enterpriseinfo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description: enterprise_info
 * @Author: jeecg-boot
 * @Date: 2025-11-13
 * @Version: V1.0
 */
@Data
@TableName("enterprise_info")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description = "enterprise_info")
public class EnterpriseInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(type = IdType.ASSIGN_ID)
    @Excel(name = "主键ID", width = 20)
    @Schema(description = "主键ID")
    private String id;

    /** 企业名称 */
    @Excel(name = "企业名称", width = 30)
    @Schema(description = "企业名称")
    private String companyName;

    /** 企业简介 */
    @Excel(name = "企业简介", width = 60)
    @Schema(description = "企业简介")
    private String introduction;

    /** 启用状态（1-启用，0-停用） */
    @Excel(name = "启用状态", width = 10, replace = {"启用_1", "停用_0"})
    @Schema(description = "启用状态（1-启用，0-停用）")
    private String status;

    /** 企业LOGO */
    @Excel(name = "企业LOGO", width = 30)
    @Schema(description = "企业LOGO")
    private String logoUrl;

    /** 企业地址 */
    @Excel(name = "企业地址", width = 40)
    @Schema(description = "企业地址")
    private String address;

    /** 联系人 */
    @Excel(name = "联系人", width = 20)
    @Schema(description = "联系人")
    private String contactPerson;

    /** 联系电话 */
    @Excel(name = "联系电话", width = 20)
    @Schema(description = "联系电话")
    private String contactPhone;

    /** 其他说明 */
    @Excel(name = "其他说明", width = 40)
    @Schema(description = "其他说明")
    private String remark;

    /** 创建人 */
    @Schema(description = "创建人")
    private String createBy;

    /** 创建时间 */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private Date createTime;

    /** 更新人 */
    @Schema(description = "更新人")
    private String updateBy;

    /** 更新时间 */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间")
    private Date updateTime;
}


