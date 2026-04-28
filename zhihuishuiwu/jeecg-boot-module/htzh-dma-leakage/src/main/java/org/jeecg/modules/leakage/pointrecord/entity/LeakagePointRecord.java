package org.jeecg.modules.leakage.pointrecord.entity;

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
 * @Description: leakage_point_record
 * @Author: jeecg-boot
 * @Date:   2025-07-14
 * @Version: V1.0
 */
@Data
@TableName("leakage_point_record")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="leakage_point_record")
public class LeakagePointRecord implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private java.lang.String id;
	/**漏点表id*/
	@Excel(name = "漏点表id", width = 15)
    @Schema(description = "漏点表id")
    private java.lang.String dmaPointId;
	/**漏损时间*/
	@Excel(name = "漏损时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "漏损时间")
    private java.util.Date leakTime;
	/**漏损水量(m3)*/
	@Excel(name = "漏损水量(m3)", width = 15)
    @Schema(description = "漏损水量(m3)")
    private java.lang.String leakVolume;
	/**持续时长(h)*/
	@Excel(name = "持续时长(h)", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "持续时长(h)")
    private java.lang.String durationTime;
	/**漏损原因*/
	@Excel(name = "漏损原因", width = 15)
    @Schema(description = "漏损原因")
    private java.lang.String leakReason;
	/**漏损来源*/
	@Excel(name = "漏损来源", width = 15)
    @Schema(description = "漏损来源")
    private java.lang.String leakFrom;
	/**修复时间*/
	@Excel(name = "修复时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "修复时间")
    private java.util.Date repairTime;
	/**漏损风险*/
	@Excel(name = "漏损风险", width = 15)
    @Schema(description = "漏损风险")
    private java.lang.String laekRisk;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @Schema(description = "备注")
    private java.lang.String remark;
}
