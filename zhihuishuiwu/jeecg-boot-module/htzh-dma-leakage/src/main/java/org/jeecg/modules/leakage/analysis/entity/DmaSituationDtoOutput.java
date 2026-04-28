package org.jeecg.modules.leakage.analysis.entity;

/**
 * @Author: chenqp
 * @Description
 * @Date: Created in 16:20 2025/7/18
 * @Modifeied By:
 */

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
public class DmaSituationDtoOutput implements Serializable {
    // 分区ID
    private String dmaInfoId;

    // 分区名称
    private String dmaName;

    // GIS范围GeoJson
    private String geoJson;

    // 报警等级统计
    private List<AlarmLevelCount> alarmLevelList;

    // 设备报警列表
    private List<DeviceAlarm> deviceAlarmList;
    // 总供水量
    private BigDecimal totalWaterSupply;

    // 总用水量
    private BigDecimal totalWaterConsumption;

    // 总售水量
    private BigDecimal totalWaterSell;

    // 漏损水量
    private BigDecimal leakageWater;

    // 漏损率
    private BigDecimal leakageRate;

    // 产销差量
    private BigDecimal diffValue;

    // 产销差率
    private BigDecimal diffRate;

    // 夜间最小流量趋势
    private List<NightMinFlowTrend> nightMinFlowTrendList;

    @Data
    public static class AlarmLevelCount {
        // 报警等级
        private String level;
        // 数量
        private Integer count;
    }

    @Data
    public static class DeviceAlarm {
        // 设备地址
        private String deviceAddr;
        // 报警内容
        private String alarmContent;
    }

    @Data
    public static class NightMinFlowTrend {
        // 日期
        private String date;
        // 最小流量
        private BigDecimal minFlow;
    }
}