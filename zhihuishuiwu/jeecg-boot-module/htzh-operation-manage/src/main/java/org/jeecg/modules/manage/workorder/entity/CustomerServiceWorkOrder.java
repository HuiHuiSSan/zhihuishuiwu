package org.jeecg.modules.manage.workorder.entity;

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
import java.util.Date;

/**
 * @Description: 客服工单
 * @Author: jeecg-boot
 * @Date: 2025-10-31
 * @Version: V1.0
 */
@Data
@TableName("customer_service_work_order")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description = "客服工单")
public class CustomerServiceWorkOrder implements Serializable {
    private static final long serialVersionUID = 1L;

    /**主键*/
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private String id;
    
    /**姓名*/
    @Excel(name = "姓名", width = 15)
    @Schema(description = "姓名")
    private String userName;
    
    /**联系方式*/
    @Excel(name = "联系方式", width = 15)
    @Schema(description = "联系方式")
    private String contactPhone;
    
    /**住址*/
    @Excel(name = "住址", width = 20)
    @Schema(description = "住址")
    private String address;
    
    /**工单内容*/
    @Excel(name = "工单内容", width = 30)
    @Schema(description = "工单内容")
    private String content;
    
    /**工单状态 0-待处理 1-处理中 2-已完成 3-已关闭*/
    @Excel(name = "工单状态", width = 15, dicCode = "work_order_status")
    @Dict(dicCode = "work_order_status")
    @Schema(description = "工单状态")
    private String status;
    
    /**创建人*/
    @Schema(description = "创建人")
    private String createBy;
    
    /**创建日期*/
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建日期")
    private Date createTime;
    
    /**更新人*/
    @Schema(description = "更新人")
    private String updateBy;
    
    /**更新日期*/
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新日期")
    private Date updateTime;
    
    /**所属部门*/
    @Schema(description = "所属部门")
    private String sysOrgCode;
}

