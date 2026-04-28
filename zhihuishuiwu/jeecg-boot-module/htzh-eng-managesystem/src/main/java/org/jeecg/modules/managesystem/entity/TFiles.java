package org.jeecg.modules.managesystem.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.time.LocalDate;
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
 * @Description: 工程档案
 * @Author: jeecg-boot
 * @Date:   2025-08-05
 * @Version: V1.0
 */
@Data
@TableName("t_files")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="工程档案")
public class TFiles implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键id*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键id")
    private java.lang.String id;
	/**主表id*/
	@Excel(name = "主表id", width = 15)
    @Schema(description = "主表id")
    private java.lang.String pid;
	/**类型*/
	@Excel(name = "类型", width = 15)
    @Schema(description = "类型")
    private java.lang.String type;
	/**文件名称*/
	@Excel(name = "文件名称", width = 15)
    @Schema(description = "文件名称")
    private java.lang.String fileName;
	/**文件后缀*/
	@Excel(name = "文件后缀", width = 15)
    @Schema(description = "文件后缀")
    private java.lang.String fileExtension;
	/**文件地址*/
	@Excel(name = "文件地址", width = 15)
    @Schema(description = "文件地址")
    private java.lang.String fileUrl;
	/**文件类型 0附件 1图片*/
	@Excel(name = "文件类型 0附件 1图片", width = 15)
    @Schema(description = "文件类型 0附件 1图片")
    private java.lang.String fileType;
	/**附件名称*/
	@Excel(name = "附件名称", width = 15)
    @Schema(description = "附件名称")
    private java.lang.String originFileFame;
	/**创建人*/
    @Schema(description = "创建人")
    private java.lang.String createBy;
	/**创建时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "创建时间")
    private LocalDate createTime;
	/**更新人*/
    @Schema(description = "更新人")
    private java.lang.String updateBy;
	/**更新时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "更新时间")
    private LocalDate updateTime;
	/**删除状态 0 未删除 1 已删除*/
	@Excel(name = "删除状态 0 未删除 1 已删除", width = 15)
    @Schema(description = "删除状态 0 未删除 1 已删除")
    private java.lang.String delFlag;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @Schema(description = "备注")
    private java.lang.String remark;

    private java.lang.String filesList;
    @TableField(exist = false)
    private java.lang.String projectCode;
}
