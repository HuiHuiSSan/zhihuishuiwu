package org.jeecg.modules.manage.project.entity;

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
 * @Description: project_engineering_type
 * @Author: jeecg-boot
 * @Date:   2025-07-01
 * @Version: V1.0
 */
@Data
@TableName("project_engineering_type")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="project_engineering_type")
public class ProjectEngineeringType implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键ID*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private String id;
	/**工程类型名称*/
	@Excel(name = "工程类型名称", width = 15)
    @Schema(description = "工程类型名称")
    private String name;
	/**工程类型编码*/
	@Excel(name = "工程类型编码", width = 15)
    @Schema(description = "工程类型编码")
    private String code;
	/**是否聚合*/
	@Excel(name = "是否聚合", width = 15)
    @Schema(description = "是否聚合")
    private String isAggregate;
	/**是否展示*/
	@Excel(name = "是否展示", width = 15)
    @Schema(description = "是否展示")
    private String isDisplay;
	/**正常图URL*/
	@Excel(name = "正常图URL", width = 15)
    @Schema(description = "正常图URL")
    private String normalImgUrl;
	/**离线图URL*/
	@Excel(name = "离线图URL", width = 15)
    @Schema(description = "离线图URL")
    private String offlineImgUrl;
	/**报警图URL*/
	@Excel(name = "报警图URL", width = 15)
    @Schema(description = "报警图URL")
    private String alarmImgUrl;
	/**创建人*/
    @Schema(description = "创建人")
    private String createBy;
	/**创建时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "创建时间")
    private Date createTime;
	/**更新人*/
    @Schema(description = "更新人")
    private String updateBy;
	/**更新时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "更新时间")
    private Date updateTime;
}
