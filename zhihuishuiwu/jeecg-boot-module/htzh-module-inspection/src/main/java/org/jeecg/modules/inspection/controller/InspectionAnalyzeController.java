package org.jeecg.modules.inspection.controller;

import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.inspection.entity.InspectionRecord;
import org.jeecg.modules.inspection.entity.InspectionRepairWorkOrder;
import org.jeecg.modules.inspection.service.IInspectionAnalyzeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * @Description: 巡检分析
 * @Author: jeecg-boot
 * @Date:   2025-08-20
 * @Version: V1.0
 */
@RestController
@RequestMapping("/inspection/analyze")
public class InspectionAnalyzeController {

    @Autowired
    private IInspectionAnalyzeService iInspectionAnalyzeService;

    /**
     * 获取巡检指标统计
     * @param startTime 开始时间(格式: yyyy-MM-dd)
     * @param endTime 结束时间(格式: yyyy-MM-dd)
     * @return 统计结果Map
     */
    @GetMapping("/comprehensiveStats")
    public Result<Map<String, Object>> getComprehensiveStats(
            @RequestParam(value = "startTime", required = false) String startTime,
            @RequestParam(value = "endTime", required = false) String endTime) {
        final Map<String, Object> comprehensiveStats = iInspectionAnalyzeService.getComprehensiveStats(startTime, endTime);
        return Result.OK(comprehensiveStats);
    }

    /**
     * 巡检任务趋势
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计结果列表
     */
    @GetMapping("/monthlyTaskStats")
    public Result<Map<String, Object>> getMonthlyTaskStats(
            @RequestParam(value = "startTime", required = false) String startTime,
            @RequestParam(value = "endTime", required = false) String endTime) {
        final Map<String, Object> monthlyTaskStats = iInspectionAnalyzeService.getMonthlyTaskStats(startTime, endTime);
        return Result.OK(monthlyTaskStats);
    }

    /**
     * 巡检任务统计表
     * @param startTime 开始时间(格式: yyyy-MM-dd)
     * @param endTime 结束时间(格式: yyyy-MM-dd)
     * @return 统计结果列表
     */
    @GetMapping("/byInspector")
    public Result<List<InspectionRecord>> getStatsByInspector(
            @RequestParam(value = "startTime", required = false) String startTime,
            @RequestParam(value = "endTime", required = false) String endTime) {
        final List<InspectionRecord> statsByInspector = iInspectionAnalyzeService.getStatsByInspector(startTime, endTime);
        return Result.OK(statsByInspector);
    }

    /**
     * 维修工单状态
     * @param startTime 开始时间(格式: yyyy-MM 或 yyyy-MM-dd)
     * @param endTime 结束时间(格式: yyyy-MM 或 yyyy-MM-dd)
     * @return 统计结果Map
     */
    @GetMapping("/statePercentages")
    public Result<Map<String, Object>> getStatePercentages(
            @RequestParam(value = "startTime", required = false) String startTime,
            @RequestParam(value = "endTime", required = false) String endTime) {
        final Map<String, Object> workOrderStatePercentages = iInspectionAnalyzeService.getWorkOrderStatePercentages(startTime, endTime);
        return Result.OK(workOrderStatePercentages);
    }

    /**
     * 故障类型
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 格式化后的百分比字符串
     */
    @GetMapping("/taskSourceStats")
    public Result<?> getTaskSourceStats(
            @RequestParam(name = "startTime", required = true) String startTime,
            @RequestParam(name = "endTime", required = true) String endTime,
            @RequestParam(name = "queryType", defaultValue = "month") String queryType) {

        try {
            Map<String, Object> result = iInspectionAnalyzeService.getTaskSourceStatsMap(startTime, endTime, queryType);
            return Result.ok(result);
        } catch (Exception e) {
            return Result.error("获取任务来源统计失败: " + e.getMessage());
        }
    }

    /**
     * 维修工单趋势分析
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 格式化后的百分比字符串
     */
    @GetMapping("/completionRateTrend")
    public Result<?> calculateCompletionRateTrend(
            @RequestParam(name = "startTime", required = true) String startTime,
            @RequestParam(name = "endTime", required = true) String endTime,
            @RequestParam(name = "queryType", defaultValue = "month") String queryType) {

        try {
            Map<String, Object> result = iInspectionAnalyzeService.calculateCompletionRateTrend(startTime, endTime, queryType);
            return Result.ok(result);
        } catch (Exception e) {
            return Result.error("获取完成率趋势失败: " + e.getMessage());
        }
    }

    /**
     * 工单指标
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 格式化后的百分比字符串
     */
    @GetMapping("/completionStats")
    public Result<Map<String, Object>> getCompletionStats(
            @RequestParam(value = "startTime", required = false) String startTime,
            @RequestParam(value = "endTime", required = false) String endTime) {
        final Map<String, Object> workOrderCompletionStats = iInspectionAnalyzeService.getWorkOrderCompletionStats(startTime, endTime);
        return Result.ok(workOrderCompletionStats);
    }

    /**
     * 维修工单统计表
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 格式化后的百分比字符串
     */
    @GetMapping("/byRepairPerson")
    public Result<List<InspectionRepairWorkOrder>> getStatsByRepairPerson(
            @RequestParam(value = "startTime", required = false) String startTime,
            @RequestParam(value = "endTime", required = false) String endTime) {
        final List<InspectionRepairWorkOrder> statsByRepairPerson = iInspectionAnalyzeService.getStatsByRepairPerson(startTime, endTime);
        return Result.ok(statsByRepairPerson);
    }
}
