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

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 12345 工单登记（独立表，字段与热线登记不同）
 */
@Data
@TableName("registration_12345")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description = "12345工单登记")
public class Registration12345 implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private String id;

    /** 工单状态 1待处理 2已处理 */
    @Excel(name = "工单状态", width = 12, replace = {"待处理_1", "已处理_2"})
    @Schema(description = "工单状态")
    private String workOrderStatus;

    /** 工单编号 */
    @Excel(name = "工单编号", width = 18)
    @Schema(description = "工单编号")
    private String workOrderNo;

    /** 联系人 */
    @Excel(name = "联系人", width = 15)
    @Schema(description = "联系人")
    private String contactName;

    /** 联系电话 */
    @Excel(name = "联系电话", width = 15)
    @Schema(description = "联系电话")
    private String contactPhone;

    /** 营商环境 */
    @Excel(name = "营商环境", width = 15)
    @Schema(description = "营商环境")
    private String businessEnvironment;

    /** 联系地址 */
    @Excel(name = "联系地址", width = 25)
    @Schema(description = "联系地址")
    private String contactAddress;

    /** 受理人员 */
    @Excel(name = "受理人员", width = 15)
    @Schema(description = "受理人员")
    private String acceptor;

    /** 受理员编号 */
    @Excel(name = "受理员编号", width = 15)
    @Schema(description = "受理员编号")
    private String acceptorNo;

    /** 受理渠道 */
    @Excel(name = "受理渠道", width = 12)
    @Schema(description = "受理渠道")
    private String acceptChannel;

    /** 办理类型 */
    @Excel(name = "办理类型", width = 12)
    @Schema(description = "办理类型")
    private String handleType;

    /** 来电类别 */
    @Excel(name = "来电类别", width = 12)
    @Schema(description = "来电类别")
    private String callCategory;

    /** 紧急程度 */
    @Excel(name = "紧急程度", width = 12, dicCode = "hotline_urgency_level")
    @Schema(description = "紧急程度")
    @Dict(dicCode = "hotline_urgency_level")
    private String urgencyLevel;

    /** 处理时限（小时），与热线登记一致 */
    @Excel(name = "处理时限", width = 12, dicCode = "hotline_processing_limit")
    @Schema(description = "处理时限")
    @Dict(dicCode = "hotline_processing_limit")
    private String processingLimit;

    /** 问题分类 */
    @Excel(name = "问题分类", width = 15)
    @Schema(description = "问题分类")
    private String problemCategory;

    /** 是否保密 Y/N */
    @Excel(name = "是否保密", width = 10, replace = {"是_Y", "否_N"})
    @Schema(description = "是否保密")
    private String isConfidential;

    /** 是否回复 Y/N */
    @Excel(name = "是否回复", width = 10, replace = {"是_Y", "否_N"})
    @Schema(description = "是否回复")
    private String isReplied;

    /** 回复备注 */
    @Excel(name = "回复备注", width = 25)
    @Schema(description = "回复备注")
    private String replyRemark;

    /** 回复图片 */
    @Excel(name = "回复图片", width = 30)
    @Schema(description = "回复图片")
    private String replyPhoto;

    /** 回复录音 */
    @Excel(name = "回复录音", width = 30)
    @Schema(description = "回复录音")
    private String replyRecording;

    /** 回复时间 */
    @Excel(name = "回复时间", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "回复时间")
    private Date replyTime;

    /** 是否回复 1是0否 */
    @Excel(name = "是否回复", width = 10, replace = {"是_1", "否_0"})
    @Schema(description = "是否回复1是0否")
    private String isReply;

    /** 问题描述 */
    @Excel(name = "问题描述", width = 30)
    @Schema(description = "问题描述")
    private String workOrderDesc;

    /** 工单接收人(用户名，多人逗号分隔)，根据问题描述中镇/街道等关键字自动匹配片区负责人 */
    @Excel(name = "工单接收人", width = 15)
    @Schema(description = "工单接收人")
    private String workOrderReceiver;

    @Schema(description = "创建人")
    private String createBy;

    /** 录入时间 */
    @Excel(name = "录入时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "录入时间")
    private Date createTime;

    @Schema(description = "更新人")
    private String updateBy;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间")
    private Date updateTime;

    @Schema(description = "所属部门")
    private String sysOrgCode;
}
