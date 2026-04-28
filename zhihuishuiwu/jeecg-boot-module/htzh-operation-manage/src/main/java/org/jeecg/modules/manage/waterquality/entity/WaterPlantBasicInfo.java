package org.jeecg.modules.manage.waterquality.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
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
 * @Description: 水厂基本信息表
 * @Author: jeecg-boot
 * @Date:   2025-01-XX
 * @Version: V1.0
 */
@Data
@TableName("water_plant_basic_info")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="水厂基本信息表")
public class WaterPlantBasicInfo implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键ID*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private java.lang.String id;
	
	/**水厂ID*/
	@Excel(name = "水厂ID", width = 36)
    @Schema(description = "水厂ID（关联project_device表）")
    private java.lang.String projectId;
	
	/**水厂名称*/
	@Excel(name = "水厂名称", width = 30)
    @Schema(description = "水厂名称")
    private java.lang.String plantName;
	
	/**水厂编码*/
	@Excel(name = "水厂编码", width = 30)
    @Schema(description = "水厂编码")
    private java.lang.String plantCode;
	
	/**位置*/
	@Excel(name = "位置", width = 50)
    @Schema(description = "位置")
    private java.lang.String location;
	
	/**实际供水规模(吨/天)*/
	@Excel(name = "实际供水规模(吨/天)", width = 20)
    @Schema(description = "实际供水规模(吨/天)")
    private java.math.BigDecimal actualSupplyScale;
	
	/**工程类型*/
	@Excel(name = "工程类型", width = 30)
    @Schema(description = "工程类型")
    private java.lang.String projectType;
	
	/**取水方式*/
	@Excel(name = "取水方式", width = 30)
    @Schema(description = "取水方式")
    private java.lang.String waterIntakeMethod;
	
	/**是否建设水质实验室*/
	@Excel(name = "是否建设水质实验室", width = 20)
    @Schema(description = "是否建设水质实验室：是/否")
    private java.lang.String hasQualityLab;
	
	/**是否有净化设施*/
	@Excel(name = "是否有净化设施", width = 20)
    @Schema(description = "是否有净化设施：是/否")
    private java.lang.String hasPurificationFacility;
	
	/**是否安装视频*/
	@Excel(name = "是否安装视频", width = 15)
    @Schema(description = "是否安装视频：是/否")
    private java.lang.String hasVideo;
	
	/**取水许可证编号*/
	@Excel(name = "取水许可证编号", width = 30)
    @Schema(description = "取水许可证编号")
    private java.lang.String waterIntakePermitNo;
	
	/**是否具有卫生许可证*/
	@Excel(name = "是否具有卫生许可证", width = 20)
    @Schema(description = "是否具有卫生许可证：是/否")
    private java.lang.String hasHealthPermit;
	
	/**卫生许可证年限*/
	@Excel(name = "卫生许可证年限", width = 20)
    @Schema(description = "卫生许可证年限")
    private java.lang.String healthPermitValidity;
	
	/**是否投入运行*/
	@Excel(name = "是否投入运行", width = 15)
    @Schema(description = "是否投入运行：是/否")
    private java.lang.String isInOperation;
	
	/**视频平台标识*/
	@Excel(name = "视频平台标识", width = 20)
    @Schema(description = "视频平台标识")
    private java.lang.String videoPlatformId;
	
	/**工程规模*/
	@Excel(name = "工程规模", width = 20)
    @Schema(description = "工程规模")
    private java.lang.String projectScale;
	
	/**设计供水人口*/
	@Excel(name = "设计供水人口", width = 15)
    @Schema(description = "设计供水人口")
    private java.lang.Integer designedSupplyPopulation;
	
	/**实际供水人口*/
	@Excel(name = "实际供水人口", width = 15)
    @Schema(description = "实际供水人口")
    private java.lang.Integer actualSupplyPopulation;
	
	/**设计供水规模(吨/天)*/
	@Excel(name = "设计供水规模(吨/天)", width = 20)
    @Schema(description = "设计供水规模(吨/天)")
    private java.math.BigDecimal designedSupplyScale;
	
	/**农村日平均供水量(m³)*/
	@Excel(name = "农村日平均供水量(m³)", width = 20)
    @Schema(description = "农村日平均供水量(m³)")
    private java.math.BigDecimal ruralDailyAvgSupply;
	
	/**人均用水量(吨/天)*/
	@Excel(name = "人均用水量(吨/天)", width = 15)
    @Schema(description = "人均用水量(吨/天)")
    private java.math.BigDecimal perCapitaConsumption;
	
	/**经度*/
	@Excel(name = "经度", width = 15)
    @Schema(description = "经度")
    private java.math.BigDecimal lng;
	
	/**纬度*/
	@Excel(name = "纬度", width = 15)
    @Schema(description = "纬度")
    private java.math.BigDecimal lat;
	
	/**是否建立自动化检测*/
	@Excel(name = "是否建立自动化检测", width = 20)
    @Schema(description = "是否建立自动化检测：是/否")
    private java.lang.String hasAutomatedDetection;
	
	/**是否有消毒方式*/
	@Excel(name = "是否有消毒方式", width = 20)
    @Schema(description = "是否有消毒方式：是/否")
    private java.lang.String hasDisinfectionMethod;
	
	/**是否具有取水许可证*/
	@Excel(name = "是否具有取水许可证", width = 20)
    @Schema(description = "是否具有取水许可证：是/否")
    private java.lang.String hasWaterIntakePermit;
	
	/**取水许可证年限*/
	@Excel(name = "取水许可证年限", width = 20)
    @Schema(description = "取水许可证年限")
    private java.lang.String waterIntakePermitValidity;
	
	/**卫生许可证号*/
	@Excel(name = "卫生许可证号", width = 30)
    @Schema(description = "卫生许可证号")
    private java.lang.String healthPermitNo;
	
	/**是否属于城市管网延伸*/
	@Excel(name = "是否属于城市管网延伸", width = 25)
    @Schema(description = "是否属于城市管网延伸：是/否")
    private java.lang.String isUrbanNetworkExtension;
	
	/**投入运行时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Excel(name = "投入运行时间", width = 15, format = "yyyy-MM-dd")
    @Schema(description = "投入运行时间")
    private java.util.Date operationStartDate;
	
	/**县域统管公司*/
	@Excel(name = "县域统管公司", width = 30)
    @Schema(description = "县域统管公司")
    private java.lang.String countyManagementCompany;
	
	/**到25年底拟保留小型供水工程*/
	@Excel(name = "到25年底拟保留小型供水工程", width = 50)
    @Schema(description = "到25年底拟保留小型供水工程")
    private java.lang.String smallProjectRetentionPlan;
	
	/**水厂概况图片（多张图片路径，JSON格式存储）*/
	@Excel(name = "水厂概况图片", width = 50)
    @Schema(description = "水厂概况图片（多张图片路径，JSON格式存储）")
    private java.lang.String plantOverviewImages;
	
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
