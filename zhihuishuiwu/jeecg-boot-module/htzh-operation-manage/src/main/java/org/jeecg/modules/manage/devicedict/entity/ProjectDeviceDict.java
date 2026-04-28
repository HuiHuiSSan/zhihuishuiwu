package org.jeecg.modules.manage.devicedict.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableLogic;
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
 * @Description: project_device_dict
 * @Author: jeecg-boot
 * @Date:   2025-07-01
 * @Version: V1.0
 */
@Data
@TableName("project_device_dict")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="project_device_dict")
public class ProjectDeviceDict implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键ID*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private String id;
	/**工程表主键*/
	@Excel(name = "工程表主键", width = 15)
    @Schema(description = "工程表主键")
    private String projectTypeId;
	/**字段值*/
	@Excel(name = "字段值", width = 15)
    @Schema(description = "字段值")
    private String dictCode;
	/**字段名称*/
	@Excel(name = "字段名称", width = 15)
    @Schema(description = "字段名称")
    private String dictName;
	/**字段类型*/
	@Excel(name = "字段类型", width = 15)
    @Schema(description = "字段类型")
    private String dictType;
	/**字段长度*/
	@Excel(name = "字段长度", width = 15)
    @Schema(description = "字段长度")
    private String dictLength;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @Schema(description = "备注")
    private String remark;
	/**是否展示*/
	@Excel(name = "是否展示", width = 15)
    @Schema(description = "是否展示")
    private String isShow;
	/**创建时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "创建时间")
    private Date createTime;
	/**创建人*/
    @Schema(description = "创建人")
    private String createBy;
	/**更新人*/
    @Schema(description = "更新人")
    private String updateBy;
	/**更新时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "更新时间")
    private Date updateTime;
}
