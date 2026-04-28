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
 * @Description: 水厂管理单位信息表
 * @Author: jeecg-boot
 * @Date:   2025-01-XX
 * @Version: V1.0
 */
@Data
@TableName("water_plant_management")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="水厂管理单位信息表")
public class WaterPlantManagement implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键ID*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private java.lang.String id;
	
	/**水厂ID*/
	@Excel(name = "水厂ID", width = 36)
    @Schema(description = "水厂ID（关联project_device表）")
    private java.lang.String projectId;
	
	/**工程运行管理单位名称*/
	@Excel(name = "工程运行管理单位名称", width = 30)
    @Schema(description = "工程运行管理单位名称")
    private java.lang.String operationUnitName;
	
	/**工程运行管理单位性质*/
	@Excel(name = "工程运行管理单位性质", width = 20)
    @Schema(description = "工程运行管理单位性质")
    private java.lang.String operationUnitNature;
	
	/**运行管理责任人*/
	@Excel(name = "运行管理责任人", width = 20)
    @Schema(description = "运行管理责任人")
    private java.lang.String operationManager;
	
	/**联系电话*/
	@Excel(name = "联系电话", width = 20)
    @Schema(description = "联系电话")
    private java.lang.String operationPhone;
	
	/**管理人数*/
	@Excel(name = "管理人数", width = 15)
    @Schema(description = "管理人数")
    private java.lang.Integer managementCount;
	
	/**政府负责人姓名*/
	@Excel(name = "政府负责人姓名", width = 20)
    @Schema(description = "政府负责人姓名")
    private java.lang.String governmentManagerName;
	
	/**政府负责人职务*/
	@Excel(name = "政府负责人职务", width = 20)
    @Schema(description = "政府负责人职务")
    private java.lang.String governmentManagerPosition;
	
	/**监管负责人*/
	@Excel(name = "监管负责人", width = 20)
    @Schema(description = "监管负责人")
    private java.lang.String supervisoryManager;
	
	/**监管负责人电话*/
	@Excel(name = "监管负责人电话", width = 20)
    @Schema(description = "监管负责人电话")
    private java.lang.String supervisoryManagerPhone;
	
	/**政府负责人联系电话*/
	@Excel(name = "政府负责人联系电话", width = 20)
    @Schema(description = "政府负责人联系电话")
    private java.lang.String governmentManagerPhone;
	
	/**监管部门名称*/
	@Excel(name = "监管部门名称", width = 30)
    @Schema(description = "监管部门名称")
    private java.lang.String supervisoryDepartmentName;
	
	/**监管负责人职务*/
	@Excel(name = "监管负责人职务", width = 20)
    @Schema(description = "监管负责人职务")
    private java.lang.String supervisoryManagerPosition;
	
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
