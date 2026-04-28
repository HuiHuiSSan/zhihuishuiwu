package org.htzh.module.management.devices.vo;

import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

/**
 * 设备历史数据导出VO
 * 用于设备历史数据CSV导出的数据传输对象
 * 包含时间字段和完整的数据JSON字符串
 */
@Data
public class DeviceHistoryDataExportVO {
    
    /** 时间戳 */
//    @Excel(name = "时间戳", orderNum = "0", width = 20)
    private Long timestamp;
    
    /** 时间字符串 */
    @Excel(name = "时间", width = 25)
    private String timeStr;
    
    /** 数据JSON - 格式为[{name:propertyName,formatValue:formatValue},{name:propertyName,formatValue:formatValue}...] */
    @Excel(name = "数据json", dynamic = true, dynamicField = "name", dynamicVal = "formatValue", dynamicKeepSelf = false)
    private String dataJson;
    
    public DeviceHistoryDataExportVO() {}
    
    public DeviceHistoryDataExportVO(Long timestamp, String timeStr, String dataJson) {
        this.timestamp = timestamp;
        this.timeStr = timeStr;
        this.dataJson = dataJson;
    }
}