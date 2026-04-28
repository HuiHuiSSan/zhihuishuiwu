package org.jeecg.modules.manage.waterquality.entity;

import java.io.Serializable;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 水质日报检测项
 * @Author: jeecg-boot
 * @Date:   2025-01-XX
 * @Version: V1.0
 */
@Data
@TableName("water_quality_daily_item")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="水质日报检测项")
public class WaterQualityDailyItem implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键ID*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private java.lang.String id;
	
	/**报告ID*/
    @Schema(description = "报告ID")
    private java.lang.String reportId;
	
	/**检测项目*/
	@Excel(name = "检测项目", width = 20)
    @Schema(description = "检测项目")
    private java.lang.String testItem;
	
	/**检测依据*/
	@Excel(name = "检测依据", width = 30)
    @Schema(description = "检测依据")
    private java.lang.String testBasis;
	
	/**检测结果*/
	@Excel(name = "检测结果", width = 15)
    @Schema(description = "检测结果")
    private java.lang.String testResult;
	
	/**标准值*/
	@Excel(name = "标准值", width = 20)
    @Schema(description = "标准值")
    private java.lang.String standardValue;
	
	/**是否合格：1-是，0-否*/
	@Excel(name = "是否合格", width = 15, dicCode = "yn")
    @Schema(description = "是否合格：1-是，0-否")
    private java.lang.Integer isQualified;
	
	/**排序号*/
    @Schema(description = "排序号")
    private java.lang.Integer sortOrder;
}
