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
 * @Description: 水质日报检测
 * @Author: jeecg-boot
 * @Date:   2025-01-XX
 * @Version: V1.0
 */
@Data
@TableName("water_quality_daily_report")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="水质日报检测")
public class WaterQualityDailyReport implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键ID*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private java.lang.String id;
	
	/**标题*/
	@Excel(name = "标题", width = 30)
    @Schema(description = "标题")
    private java.lang.String title;
	
	/**上报日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Excel(name = "上报日期", width = 15, format = "yyyy-MM-dd")
    @Schema(description = "上报日期")
    private java.util.Date reportDate;
	
	/**说明*/
	@Excel(name = "说明", width = 50)
    @Schema(description = "说明")
    private java.lang.String description;
	
	/**文件路径*/
	@Excel(name = "文件路径", width = 50)
    @Schema(description = "文件路径")
    private java.lang.String filePath;
	
	/**责任编辑人*/
	@Excel(name = "责任编辑人", width = 15)
    @Schema(description = "责任编辑人")
    private java.lang.String editor;
	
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
