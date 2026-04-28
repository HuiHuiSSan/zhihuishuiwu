package org.jeecg.modules.inspection.service;

import java.util.List;
import java.util.Map;

public interface IIndexService {

    //驾驶舱---故障来源分析
    Map<String, Object> getTaskSourceStatsMap();

    //驾驶舱---工单完成情况分析
    Map<String, Object> getWorkOrderStatePercentages();

    //驾驶舱---工单完成率分析
    Map<String, Object> calculateCompletionRateTrend();

    //驾驶舱---巡检人员上报事件统计
    Map<String, Integer> countInspectionContentPerInspector();

    //驾驶舱---巡检任务完成率分析
    Map<String, Object> getMonthlyTaskStats();

    //驾驶舱---巡检完成率+维修完成率
    Map<String, String> calculateCompletionRates();

    //驾驶舱---综合统计接口（上月办结率、上月完成率、巡检总里程、巡检完成率、巡检任务总数）
    Map<String, Object> getInspectionDashboardStats();

    //驾驶舱---月度巡检维修任务统计
    Map<String, Object> getMonthlyInspectionRepairStats();
}
