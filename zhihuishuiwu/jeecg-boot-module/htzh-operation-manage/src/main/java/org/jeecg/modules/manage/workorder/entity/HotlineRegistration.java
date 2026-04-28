package org.jeecg.modules.manage.workorder.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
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

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * @Description: 热线登记
 * @Author: jeecg-boot
 * @Date: 2025-11-07
 * @Version: V1.0
 */
@Data
@TableName("hotline_registration")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description = "热线登记")
public class HotlineRegistration implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private String id;

    /** 工单编号（自动生成，不可修改） */
    @Excel(name = "工单编号", width = 18)
    @Schema(description = "工单编号")
    private String workOrderNo;

    /** 主叫号码 */
    @Excel(name = "主叫号码", width = 15)
    @Schema(description = "主叫号码")
    private String callerNumber;

    /** 客户名称 */
    @Excel(name = "客户名称", width = 15)
    @Schema(description = "客户名称")
    private String customerName;

    /** 客户地址 */
    @Excel(name = "客户地址", width = 25)
    @Schema(description = "客户地址")
    private String customerAddress;

    /** 是否已报障 Y/N */
    @Excel(name = "是否已报障", width = 10, replace = {"是_Y", "否_N"})
    @Schema(description = "是否已报障")
    private String isReported;

    /** 卡号 */
    @Excel(name = "卡号", width = 15)
    @Schema(description = "卡号")
    private String cardNo;

    /** 工单类别 */
    @Excel(name = "工单类别", width = 15, dicCode = "hotline_order_category")
    @Schema(description = "工单类别")
    @Dict(dicCode = "hotline_order_category")
    private String workOrderCategory;

    /** 工单类型 */
    @Excel(name = "工单类型", width = 12, dicCode = "hotline_order_type")
    @Schema(description = "工单类型")
    @Dict(dicCode = "hotline_order_type")
    private String workOrderType;

    /** 紧急程度 */
    @Excel(name = "紧急程度", width = 12, dicCode = "hotline_urgency_level")
    @Schema(description = "紧急程度")
    @Dict(dicCode = "hotline_urgency_level")
    private String urgencyLevel;

    /** 处理时限 */
    @Excel(name = "处理时限", width = 12, dicCode = "hotline_processing_limit")
    @Schema(description = "处理时限")
    @Dict(dicCode = "hotline_processing_limit")
    private String processingLimit;

    /** 备用联系人 */
    @Excel(name = "备用联系人", width = 15)
    @Schema(description = "备用联系人")
    private String contactName;

    /** 备用联系电话 */
    @Excel(name = "备用联系电话", width = 15)
    @Schema(description = "备用联系电话")
    private String contactPhone;

    /** 抢修站点 */
    @Excel(name = "抢修站点", width = 15, dicCode = "hotline_repair_station")
    @Schema(description = "抢修站点")
    @Dict(dicCode = "hotline_repair_station")
    private String repairStation;

    /** 工单描述 */
    @Excel(name = "工单描述", width = 30)
    @Schema(description = "工单描述")
    private String workOrderDesc;

    /** 工单接收人(用户名，多人逗号分隔)，根据工单描述中镇/街道等关键字自动匹配片区负责人 */
    @Excel(name = "工单接收人", width = 15)
    @Schema(description = "工单接收人")
    private String workOrderReceiver;

    /** 处理意见(多选，逗号分隔) */
    @Schema(description = "处理意见")
    @TableField("processing_opinion")
    private String processingOpinion;

    /** 备注 */
    @Excel(name = "备注", width = 20)
    @Schema(description = "备注")
    private String remark;

    /** 回复图片 */
    @Schema(description = "回复图片")
    private String replyPhoto;

    /** 回复录音 */
    @Schema(description = "回复录音")
    private String replyRecording;

    /** 回复时间 */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "回复时间")
    private Date replyTime;

    /** 是否回复 1是0否 */
    @Excel(name = "是否回复", width = 10, replace = {"是_1", "否_0"})
    @Schema(description = "是否回复1是0否")
    private String isReply;

    /** 创建人 */
    @Schema(description = "创建人")
    private String createBy;

    /** 创建时间 */
    @Excel(name = "创建时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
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

    /** 所属部门 */
    @Schema(description = "所属部门")
    private String sysOrgCode;
}

