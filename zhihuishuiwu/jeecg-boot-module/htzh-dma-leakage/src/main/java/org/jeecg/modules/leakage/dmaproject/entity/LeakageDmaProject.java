package org.jeecg.modules.leakage.dmaproject.entity;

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
 * @Description: leakage_dma_project
 * @Author: jeecg-boot
 * @Date:   2025-07-08
 * @Version: V1.0
 */
@Data
@TableName("leakage_dma_project")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="leakage_dma_project")
public class LeakageDmaProject implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键ID*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private java.lang.String id;
	/**DMA分区ID*/
	@Excel(name = "DMA分区ID", width = 15)
    @Schema(description = "DMA分区ID")
    private java.lang.String dmaInfoId;
	/**工程ID*/
	@Excel(name = "工程ID", width = 15)
    @Schema(description = "工程ID")
    private java.lang.String projectDeviceId;

}
