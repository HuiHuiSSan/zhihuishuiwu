package org.jeecg.modules.inspection.entity;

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
 * @Description: 巡检路线子表
 * @Author: jeecg-boot
 * @Date:   2025-07-11
 * @Version: V1.0
 */
@Data
@TableName("inspection_route_subtable")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="巡检路线子表")
public class InspectionRouteSubtable implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键id*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键id")
    private java.lang.String id;
	/**巡查对象id*/
	@Excel(name = "巡查对象id", width = 15)
    @Schema(description = "巡查对象id")
    private java.lang.String objectId;
	/**巡查对象名称*/
	@Excel(name = "巡查对象名称", width = 15)
    @Schema(description = "巡查对象名称")
    private java.lang.String objectName;
	/**路线id*/
	@Excel(name = "路线id", width = 15)
    @Schema(description = "路线id")
    private java.lang.String routeId;
	/**巡检路线编号*/
	@Excel(name = "巡检路线编号", width = 15)
    @Schema(description = "巡检路线编号")
    private java.lang.String routeCode;
	/**巡检路线名称*/
	@Excel(name = "巡检路线名称", width = 15)
    @Schema(description = "巡检路线名称")
    private java.lang.String routeName;
	/**巡查点id*/
	@Excel(name = "巡查点id", width = 15)
    @Schema(description = "巡查点id")
    private java.lang.String dropId;
	/**巡查点编号*/
	@Excel(name = "巡查点编号", width = 15)
    @Schema(description = "巡查点编号")
    private java.lang.String dropCode;
	/**巡查点名称*/
	@Excel(name = "巡查点名称", width = 15)
    @Schema(description = "巡查点名称")
    private java.lang.String dropName;
    /**序号*/
    @Excel(name = "序号", width = 15)
    @Schema(description = "序号")
    private java.lang.Long routeNum;

}
