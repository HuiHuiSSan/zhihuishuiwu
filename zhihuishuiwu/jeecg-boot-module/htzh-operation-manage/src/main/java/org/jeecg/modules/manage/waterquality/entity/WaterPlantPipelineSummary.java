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
 * @Description: 水厂管网汇总信息表
 * @Author: jeecg-boot
 * @Date:   2025-01-XX
 * @Version: V1.0
 */
@Data
@TableName("water_plant_pipeline_summary")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="水厂管网汇总信息表")
public class WaterPlantPipelineSummary implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键ID*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private java.lang.String id;
	
	/**水厂ID*/
	@Excel(name = "水厂ID", width = 36)
    @Schema(description = "水厂ID（关联project_device表）")
    private java.lang.String projectId;
	
	/**主干管网总长(km)*/
	@Excel(name = "主干管网总长(km)", width = 15)
    @Schema(description = "主干管网总长(km)")
    private java.math.BigDecimal mainPipelineTotalLength;
	
	/**主干主要管龄(年)*/
	@Excel(name = "主干主要管龄(年)", width = 15)
    @Schema(description = "主干主要管龄(年)")
    private java.lang.Integer mainPipelineAge;
	
	/**配送管网总长(km)*/
	@Excel(name = "配送管网总长(km)", width = 15)
    @Schema(description = "配送管网总长(km)")
    private java.math.BigDecimal distributionPipelineTotalLength;
	
	/**主干主要材质*/
	@Excel(name = "主干主要材质", width = 20)
    @Schema(description = "主干主要材质")
    private java.lang.String mainPipelineMaterial;
	
	/**主干主要管径*/
	@Excel(name = "主干主要管径", width = 50)
    @Schema(description = "主干主要管径")
    private java.lang.String mainPipelineDiameter;
	
	/**配送管网主要材质*/
	@Excel(name = "配送管网主要材质", width = 20)
    @Schema(description = "配送管网主要材质")
    private java.lang.String distributionPipelineMaterial;
	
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
