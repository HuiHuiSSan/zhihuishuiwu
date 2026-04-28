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
 * @Description: 水厂水源信息表
 * @Author: jeecg-boot
 * @Date:   2025-01-XX
 * @Version: V1.0
 */
@Data
@TableName("water_plant_source")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="水厂水源信息表")
public class WaterPlantSource implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键ID*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private java.lang.String id;
	
	/**水厂ID*/
	@Excel(name = "水厂ID", width = 36)
    @Schema(description = "水厂ID（关联project_device表）")
    private java.lang.String projectId;
	
	/**水源地名称*/
	@Excel(name = "水源地名称", width = 30)
    @Schema(description = "水源地名称")
    private java.lang.String sourceName;
	
	/**水源性质*/
	@Excel(name = "水源性质", width = 20)
    @Schema(description = "水源性质")
    private java.lang.String sourceNature;
	
	/**是否划定水源保护区*/
	@Excel(name = "是否划定水源保护区", width = 20)
    @Schema(description = "是否划定水源保护区：是/否")
    private java.lang.String isProtectionZone;
	
	/**保护区名称*/
	@Excel(name = "保护区名称", width = 30)
    @Schema(description = "保护区名称")
    private java.lang.String protectionZoneName;
	
	/**现状水质*/
	@Excel(name = "现状水质", width = 20)
    @Schema(description = "现状水质")
    private java.lang.String currentWaterQuality;
	
	/**主/备*/
	@Excel(name = "主/备", width = 10)
    @Schema(description = "主/备")
    private java.lang.String isMain;
	
	/**排序*/
    @Schema(description = "排序")
    private java.lang.Integer sortOrder;
	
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
