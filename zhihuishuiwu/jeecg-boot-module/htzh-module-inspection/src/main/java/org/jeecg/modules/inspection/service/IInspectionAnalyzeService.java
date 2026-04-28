package org.jeecg.modules.inspection.service;

import org.jeecg.modules.inspection.entity.InspectionRecord;
import org.jeecg.modules.inspection.entity.InspectionRepairWorkOrder;

import java.util.List;
import java.util.Map;

/**
 * @Description: 巡检分析
 * @Author: jeecg-boot
 * @Date:   2025-08-20
 * @Version: V1.0
 */
public interface IInspectionAnalyzeService {

    /**
     * 获取巡检指标统计
     * @param startTime 开始时间(格式: yyyy-MM-dd)
     * @param endTime 结束时间(格式: yyyy-MM-dd)
     * @return 统计结果Map
     */
    Map<String, Object> getComprehensiveStats(String startTime, String endTime);

    /**
     * 巡检任务趋势
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计结果列表
     */
    Map<String, Object> getMonthlyTaskStats(String startTime, String endTime);

    /**
     * 巡检任务统计表
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计结果列表
     */
    List<InspectionRecord> getStatsByInspector(String startTime, String endTime);

    /**
     * 维修工单状态
     * @param startTime 开始时间(格式: yyyy-MM 或 yyyy-MM-dd)
     * @param endTime 结束时间(格式: yyyy-MM 或 yyyy-MM-dd)
     * @return 统计结果Map
     */
    Map<String, Object> getWorkOrderStatePercentages(String startTime, String endTime);

    /**
     * 故障类型
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 格式化后的百分比字符串
     */
    Map<String, Object> getTaskSourceStatsMap(String startTime, String endTime, String queryType);

    /**
     * 维修工单趋势分析
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 格式化后的百分比字符串
     */
    Map<String, Object> calculateCompletionRateTrend(String startTime, String endTime, String queryType);

    /**
     * 工单指标
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 格式化后的百分比字符串
     */
    Map<String, Object> getWorkOrderCompletionStats(String startTime, String endTime);

    /**
     * 维修工单统计表
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 格式化后的百分比字符串
     */
    List<InspectionRepairWorkOrder> getStatsByRepairPerson(String startTime, String endTime);
}
