package org.jeecg.modules.manage.appupload.entity;

import java.io.Serializable;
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
 * @Description: APP上传管理
 * @Author: jeecg-boot
 * @Date:   2025-01-XX
 * @Version: V1.0
 */
@Data
@TableName("app_upload")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="APP上传管理")
public class AppUpload implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键ID*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private java.lang.String id;
	
	/**APP名称*/
	@Excel(name = "APP名称", width = 15)
    @Schema(description = "APP名称")
    private java.lang.String appName;
	
	/**版本号*/
	@Excel(name = "版本号", width = 15)
    @Schema(description = "版本号")
    private java.lang.String version;
	
	/**版本描述*/
	@Excel(name = "版本描述", width = 30)
    @Schema(description = "版本描述")
    private java.lang.String description;
	
	/**APK文件路径*/
	@Excel(name = "APK文件路径", width = 50)
    @Schema(description = "APK文件路径")
    private java.lang.String filePath;
	
	/**APK文件大小（字节）*/
	@Excel(name = "文件大小", width = 15)
    @Schema(description = "APK文件大小（字节）")
    private java.lang.Long fileSize;
	
	/**下载链接*/
	@Excel(name = "下载链接", width = 50)
    @Schema(description = "下载链接")
    private java.lang.String downloadUrl;
	
	/**是否启用*/
	@Excel(name = "是否启用", width = 15, dicCode = "yn")
    @Schema(description = "是否启用")
    private java.lang.Integer enabled;
	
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

