package org.jeecg.modules.manage.videoinfo.entity;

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
 * @Description: operation_video_info
 * @Author: jeecg-boot
 * @Date:   2025-07-03
 * @Version: V1.0
 */
@Data
@TableName("operation_video_info")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="operation_video_info")
public class OperationVideoInfo implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键ID*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private java.lang.String id;
	/**工程设备表主键*/
	@Excel(name = "工程设备表主键", width = 15)
    @Schema(description = "工程设备表主键")
    private java.lang.String projectDeviceId;
	/**设备名称*/
	@Excel(name = "设备名称", width = 15)
    @Schema(description = "设备名称")
    private java.lang.String deviceName;
	/**设备序列*/
	@Excel(name = "设备序列", width = 15)
    @Schema(description = "设备序列")
    private java.lang.String deviceSerial;
	/**通道号*/
	@Excel(name = "通道号", width = 15)
    @Schema(description = "通道号")
    private java.lang.String channelNumber;
	/**视频标题*/
	@Excel(name = "视频标题", width = 15)
    @Schema(description = "视频标题")
    private java.lang.String videoTitle;
	/**视频类型*/
	@Excel(name = "视频类型", width = 15)
    @Schema(description = "视频类型")
    private java.lang.String videoType;
	/**视频地址*/
	@Excel(name = "视频地址", width = 15)
    @Schema(description = "视频地址")
    private java.lang.String videoUrl;
	/**回放地址*/
	@Excel(name = "回放地址", width = 15)
    @Schema(description = "回放地址")
    private java.lang.String playbackUrl;
	/**视频描述*/
	@Excel(name = "视频描述", width = 15)
    @Schema(description = "视频描述")
    private java.lang.String videoDescription;
	/**创建时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "创建时间")
    private java.util.Date createTime;
	/**更新时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "更新时间")
    private java.util.Date updateTime;
	/**创建人*/
    @Schema(description = "创建人")
    private java.lang.String createBy;
	/**更新人*/
    @Schema(description = "更新人")
    private java.lang.String updateBy;
}
