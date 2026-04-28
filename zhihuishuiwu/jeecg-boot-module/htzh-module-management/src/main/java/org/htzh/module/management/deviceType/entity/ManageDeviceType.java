package org.htzh.module.management.deviceType.entity;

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
 * @Description: manage_device_type
 * @Author: jeecg-boot
 * @Date:   2025-07-04
 * @Version: V1.0
 */
@Data
@TableName("manage_device_type")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="manage_device_type")
public class ManageDeviceType implements Serializable {
    private static final long serialVersionUID = 1L;

	/**id*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "id")
    private java.lang.String id;
	/**设备类型名称（LORA水表、NB水表等）*/
	@Excel(name = "设备类型名称（LORA水表、NB水表等）", width = 15)
    @Schema(description = "设备类型名称（LORA水表、NB水表等）")
    private java.lang.String typeName;
	/**类型描述*/
	@Excel(name = "类型描述", width = 15)
    @Schema(description = "类型描述")
    private java.lang.String description;
}
