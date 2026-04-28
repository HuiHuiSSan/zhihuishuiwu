package org.jeecg.modules.manage.waterquality.entity;

import java.io.Serializable;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 水厂文档表（水质监测报告、应急预案）
 * @Author: jeecg-boot
 * @Date:   2025-01-XX
 * @Version: V1.0
 */
@Data
@TableName("water_plant_document")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="水厂文档表")
public class WaterPlantDocument implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键ID*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private java.lang.String id;
	
	/**水厂ID*/
	@Excel(name = "水厂ID", width = 36)
    @Schema(description = "水厂ID（关联project_device表）")
    private java.lang.String projectId;
	
	/**文档类型*/
	@Excel(name = "文档类型", width = 20, dicCode = "document_type")
    @Schema(description = "文档类型：quality_report-水质监测报告，emergency_plan-应急预案")
    private java.lang.String documentType;
	
	/**文档标题*/
	@Excel(name = "文档标题", width = 30)
    @Schema(description = "文档标题")
    private java.lang.String title;
	
	/**文件路径*/
	@Excel(name = "文件路径", width = 50)
    @Schema(description = "文件路径")
    private java.lang.String filePath;
	
	/**文件名称*/
	@Excel(name = "文件名称", width = 30)
    @Schema(description = "文件名称")
    private java.lang.String fileName;
	
	/**文件大小*/
	@Excel(name = "文件大小", width = 15)
    @Schema(description = "文件大小（字节）")
    private java.lang.Long fileSize;
	
	/**文件类型*/
	@Excel(name = "文件类型", width = 15)
    @Schema(description = "文件类型")
    private java.lang.String fileType;
	
	/**描述*/
	@Excel(name = "描述", width = 50)
    @Schema(description = "描述")
    private java.lang.String description;
	
	/**创建时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Excel(name = "创建时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private java.util.Date createTime;
	
	/**更新时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间")
    private java.util.Date updateTime;
	
	/**创建人*/
    @Schema(description = "创建人")
    private java.lang.String createBy;
	
	/**更新人*/
    @Schema(description = "更新人")
    private java.lang.String updateBy;
}
