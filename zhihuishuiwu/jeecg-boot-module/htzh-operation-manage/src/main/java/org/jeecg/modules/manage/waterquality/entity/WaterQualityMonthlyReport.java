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
 * @Description: 水质月报检测
 * @Author: jeecg-boot
 * @Date:   2025-01-XX
 * @Version: V1.0
 */
@Data
@TableName("water_quality_monthly_report")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="水质月报检测")
public class WaterQualityMonthlyReport implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键ID*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private java.lang.String id;
	
	/**月份（格式：yyyy-MM）*/
	@Excel(name = "月份", width = 15)
    @Schema(description = "月份（格式：yyyy-MM）")
    private java.lang.String reportMonth;
	
	/**厂站名称*/
	@Excel(name = "厂站名称", width = 15)
    @Schema(description = "厂站名称")
    private java.lang.String stationName;
	
	/**文件路径*/
	@Excel(name = "文件路径", width = 50)
    @Schema(description = "文件路径")
    private java.lang.String filePath;
	
	/**文件名称*/
	@Excel(name = "文件名称", width = 30)
    @Schema(description = "文件名称")
    private java.lang.String fileName;
	
	/**文件大小（字节）*/
	@Excel(name = "文件大小", width = 15)
    @Schema(description = "文件大小（字节）")
    private java.lang.Long fileSize;
	
	/**文件类型*/
	@Excel(name = "文件类型", width = 15)
    @Schema(description = "文件类型")
    private java.lang.String fileType;
	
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
