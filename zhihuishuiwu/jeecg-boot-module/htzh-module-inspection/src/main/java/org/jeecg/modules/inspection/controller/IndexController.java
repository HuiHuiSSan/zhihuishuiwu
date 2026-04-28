package org.jeecg.modules.inspection.controller;

import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.inspection.service.IIndexService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @Description: 驾驶舱
 * @Author: zhan
 * @Date:   2025-08-12
 * @Version: V1.0
 */
@RestController
@RequestMapping("/inspection/index")
public class IndexController {

    @Autowired
    private IIndexService iIndexService;

    /**
     * 驾驶舱---故障来源分析
     * @return
     */
    @GetMapping(value = "/getTaskSource")
    public Result<Map<String, Object>> getTaskSourceStatsMap() {
        final Map<String, Object> taskSourceStatsMap = iIndexService.getTaskSourceStatsMap();
        return Result.OK(taskSourceStatsMap);
    }

    /**
     * 驾驶舱---工单完成情况分析
     * @return
     */
    @GetMapping(value = "/getWorkOrder")
    public Result<Map<String, Object>> getWorkOrderStatePercentages() {
        final Map<String, Object> workOrderStatePercentages = iIndexService.getWorkOrderStatePercentages();
        return Result.OK(workOrderStatePercentages);
        
    }

    /**
     * 驾驶舱---工单完成率分析
     * @return
     */
    @GetMapping("/completionRateTrend")
    public Result<Map<String, Object>> getCompletionRateTrend() {
        final Map<String, Object> stringObjectMap = iIndexService.calculateCompletionRateTrend();
        return Result.OK(stringObjectMap);
    }

    /**
     * 驾驶舱---巡检人员上报事件统计
     * @return
     */
    @GetMapping("/countReportEvent")
    public Result<Map<String, Integer>> countInspectionContentPerInspector() {
        final Map<String, Integer> stringIntegerMap = iIndexService.countInspectionContentPerInspector();
        return Result.OK(stringIntegerMap);
    }

    /**
     * 驾驶舱---巡检任务完成率分析
     * @return
     */
    @GetMapping("/getMonthlyTaskStats")
    public Result<Map<String, Object>> getMonthlyTaskStats() {
        final Map<String, Object> monthlyTaskStats = iIndexService.getMonthlyTaskStats();
        return Result.OK(monthlyTaskStats);
    }

    /**
     * 驾驶舱---巡检完成率+维修完成率+巡检到位率
     * @return
     */
    @GetMapping("/completionRates")
    public Result<Map<String, String>> calculateCompletionRates() {
        final Map<String, String> stringStringMap = iIndexService.calculateCompletionRates();
        return Result.OK(stringStringMap);
    }

    /**
     *  驾驶舱---综合统计接口（上月办结率、上月完成率、巡检总里程、巡检完成率、巡检任务总数）
     * @return
     */
    @GetMapping("/getInspectionDashboardStats")
    public Result<Map<String, Object>> getInspectionDashboardStats() {
        final Map<String, Object> inspectionDashboardStats = iIndexService.getInspectionDashboardStats();
        return Result.OK(inspectionDashboardStats);
    }

    /**
     *  驾驶舱---月度巡检维修任务统计
     * @return
     */
    @GetMapping("/getMonthlyInspectionRepairStats")
    public Result<Map<String, Object>> getMonthlyInspectionRepairStats() {
        final Map<String, Object> inspectionDashboardStats = iIndexService.getMonthlyInspectionRepairStats();
        return Result.OK(inspectionDashboardStats);
    }
}
