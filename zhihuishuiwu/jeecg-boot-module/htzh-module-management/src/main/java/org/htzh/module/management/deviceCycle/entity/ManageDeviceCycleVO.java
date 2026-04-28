package org.htzh.module.management.deviceCycle.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description: 设备周期管理
 * @Author: jeecg-boot
 * @Date:   2025-07-09
 * @Version: V1.0
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="设备周期管理视图类")
public class ManageDeviceCycleVO extends ManageDeviceCycle {

    /**设备ID*/
    @Excel(name = "设备ID", width = 15)
    @Schema(description = "设备ID")
    private java.lang.String deviceId;

    /**行政区划*/
    @Schema(description = "行政区划")
    private java.lang.String region;

    /**设备名称*/
    @Excel(name = "设备名称", width = 15)
    @Schema(description = "设备名称")
    private java.lang.String deviceName;
    /**物理地址*/
    @Excel(name = "物理地址", width = 15)
    @Schema(description = "物理地址")
    private java.lang.String deviceAddress;
    /**通讯地址*/
    @Excel(name = "通讯地址", width = 15)
    @Schema(description = "通讯地址")
    private java.lang.String communicationAddress;
    /**产品ID*/
    @Excel(name = "产品ID", width = 15)
    @Schema(description = "产品ID")
    private java.lang.String productId;
    /**产品名称*/
    @Excel(name = "产品名称", width = 15)
    @Schema(description = "产品名称")
    private java.lang.String productName;
    /**工程类型*/
    @Excel(name = "工程类型", width = 15, dictTable = "project_engineering_type", dicText = "name", dicCode = "id")
    @Dict(dictTable = "project_engineering_type", dicText = "name", dicCode = "id")
    @Schema(description = "工程类型")
    private java.lang.String projectTypeId;
    /**所属工程*/
    @Excel(name = "所属工程", width = 15, dictTable = "project_device", dicText = "name", dicCode = "id")
    @Dict(dictTable = "project_device", dicText = "name", dicCode = "id")
    @Schema(description = "所属工程")
    private java.lang.String projectId;
    /**通讯协议*/
    @Excel(name = "通讯协议", width = 15)
    @Schema(description = "通讯协议")
    private java.lang.String communicationProtocol;
    /**传输方式*/
    @Excel(name = "传输方式", width = 15, dicCode = "transmission_mode")
    @Dict(dicCode = "transmission_mode")
    @Schema(description = "传输方式")
    private java.lang.String transmissionMethod;
    /**通讯模式*/
    @Excel(name = "通讯模式", width = 15)
    @Schema(description = "通讯模式")
    private java.lang.String communicationMode;
    /**设备类型*/
    @Excel(name = "设备类型", width = 15, dictTable = "manage_device_type", dicText = "type_name", dicCode = "id")
    @Dict(dictTable = "manage_device_type", dicText = "type_name", dicCode = "id")
    @Schema(description = "设备类型")
    private java.lang.String deviceTypeId;


    /**终端编号*/
    @Excel(name = "终端编号", width = 15)
    @Schema(description = "终端编号")
    private java.lang.String terminalNumber;

    /**设备厂家*/
    @Excel(name = "设备厂家", width = 15, dicCode = "equipment_manufacturer")
    @Dict(dicCode = "equipment_manufacturer")
    @Schema(description = "设备厂家")
    private java.lang.String manufacturer;


    /**设备用途*/
    @Excel(name = "设备用途", width = 15, dicCode = "equipment_use")
    @Dict(dicCode = "equipment_use")
    @Schema(description = "设备用途")
    private java.lang.String devicePurpose;

    /**DMA分区*/
    @Excel(name = "DMA分区", width = 15)
    @Schema(description = "DMA分区")
    private java.lang.String dmaAreaId;
    /**安装位置*/
    @Excel(name = "安装位置", width = 15)
    @Schema(description = "安装位置")
    private java.lang.String installationLocation;

    /**经度*/
    @Excel(name = "经度", width = 15)
    @Schema(description = "经度")
    private java.lang.Double longitude;
    /**纬度*/
    @Excel(name = "纬度", width = 15)
    @Schema(description = "纬度")
    private java.lang.Double latitude;



    /**数据来源(ht\ys)*/
    @Schema(description = "数据来源")
    private java.lang.String source;

}
