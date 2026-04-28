package org.jeecg.modules.inspection.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.jeecg.modules.inspection.entity.InspectionRecord;
import org.jeecg.modules.inspection.entity.InspectionRepairApply;
import org.jeecg.modules.inspection.entity.InspectionRepairWorkOrder;
import org.jeecg.modules.inspection.entity.InspectionTrajectory;
import org.jeecg.modules.inspection.mapper.*;
import org.jeecg.modules.inspection.service.IIndexService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Year;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * @Description: 维修验收
 * @Author: jeecg-boot
 * @Date:   2025-07-22
 * @Version: V1.0
 */
@Service
public class IndexServiceImpl implements IIndexService {

    @Autowired
    private InspectionWaitRepairMapper waitRepairMapper;

    @Autowired
    private InspectionRepairWorkOrderMapper workOrderMapper;

    @Autowired
    private InspectionRecordMapper recordMapper;

    @Autowired
    private InspectionRepairApplyMapper applyMapper;

    @Autowired
    private InspectionTrajectoryMapper trajectoryMapper;


    //驾驶舱---故障来源分析
    @Override
    public Map<String, Object> getTaskSourceStatsMap() {
        Map<String, Object> xjsb =  waitRepairMapper.getXj();
        Map<String, Object> yhsb =  waitRepairMapper.getYh();
        Map<String, Object> wxsb =  waitRepairMapper.getWx();
        Map<String, Object> gcsb =  waitRepairMapper.getGc();
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("xjsb",xjsb);
        resultMap.put("yhsb",yhsb);
        resultMap.put("wxsb",wxsb);
        resultMap.put("gcsb",gcsb);
        return resultMap;
    }

    //驾驶舱---工单完成情况分析
    @Override
    public Map<String, Object> getWorkOrderStatePercentages() {
        // 1. 统计维修工单的三种状态
        List<InspectionRepairWorkOrder> allWorkOrders = workOrderMapper.selectList(new QueryWrapper<>());
        int totalWorkOrders = allWorkOrders.size();
        int pending = 0;
        int repairing = 0;
        int completed = 0;

        for (InspectionRepairWorkOrder order : allWorkOrders) {
            String state = order.getWorkOrderState();
            if ("0".equals(state)) {
                pending++;
            } else if ("1".equals(state)) {
                repairing++;
            } else if ("2".equals(state)) {
                completed++;
            }
        }

        // 2. 统计维修申请单的待审核数量
        QueryWrapper<InspectionRepairApply> applyWrapper = new QueryWrapper<>();
        applyWrapper.eq("apply_state", "0"); // 状态为0:待审核
        int pendingReviewCount = Math.toIntExact(applyMapper.selectCount(applyWrapper));

        // 查询所有维修申请单数量
        int totalApplyCount = Math.toIntExact(applyMapper.selectCount(null));

        // 3. 计算百分比
        Map<String, Object> result = new HashMap<>(4);
        result.put("dwx", formatPercentage(pending, totalWorkOrders));  // 待维修率
        result.put("wxz", formatPercentage(repairing, totalWorkOrders)); // 维修中率
        result.put("ywc", formatPercentage(completed, totalWorkOrders)); // 已完成率
        result.put("dsh", formatPercentage(pendingReviewCount, totalApplyCount)); // 待审核率

        return result;
    }

    /**
     * 计算并格式化百分比
     * @param count 状态数量
     * @param total 总数
     * @return 格式化后的百分比数值（不带%）
     */
    private Object formatPercentage(int count, int total) {
        if (total == 0) return BigDecimal.ZERO;

        BigDecimal percentage = BigDecimal.valueOf(count * 100.0 / total)
                .setScale(2, RoundingMode.HALF_UP);
        return percentage;
    }

    //驾驶舱---工单完成率分析
    @Override
    public Map<String, Object> calculateCompletionRateTrend() {
        // 获取近5年的年份
        int currentYear = Year.now().getValue();
        List<Integer> years = new ArrayList<>();
        for (int i = 4; i >= 0; i--) {
            years.add(currentYear - i);
        }

        // 准备结果集
        Map<String, Object> result = new HashMap<>();
        result.put("xAxis", years); // X轴数据：年份列表

        List<BigDecimal> completionRates = new ArrayList<>(); // Y轴数据：完成率列表

        // 统计每年的完成率
        for (Integer year : years) {
            // 统计该年实际开始的工单数量 - 使用PostgreSQL兼容的语法
            QueryWrapper<InspectionRepairWorkOrder> startedWrapper = new QueryWrapper<>();
            startedWrapper.apply("EXTRACT(YEAR FROM actual_begin_time) = {0}", year);
            Long startedCount = workOrderMapper.selectCount(startedWrapper);

            // 统计该年实际完成的工单数量（状态为2）- 使用PostgreSQL兼容的语法
            QueryWrapper<InspectionRepairWorkOrder> completedWrapper = new QueryWrapper<>();
            completedWrapper.apply("EXTRACT(YEAR FROM actual_end_time) = {0}", year)
                    .eq("work_order_state", "2");
            Long completedCount = workOrderMapper.selectCount(completedWrapper);

            // 计算完成率
            BigDecimal rate = BigDecimal.ZERO;
            if (startedCount != null && startedCount > 0) {
                rate = BigDecimal.valueOf(completedCount * 100.0 / startedCount)
                        .setScale(2, RoundingMode.HALF_UP);
            }

            completionRates.add(rate);
        }

        result.put("yAxis", completionRates); // Y轴数据：完成率列表
        return result;
    }

    //驾驶舱---巡检人员上报事件统计
    @Override
    public Map<String, Integer> countInspectionContentPerInspector() {
        // 构建查询条件：选择巡检人名称和巡检内容字段
        QueryWrapper<InspectionRecord> queryWrapper = Wrappers.query();
        queryWrapper.select("inspection_by", "inspection_content")
                .isNotNull("inspection_by")  // 排除巡检人为空的记录
                .ne("inspection_by", "");    // 排除巡检人为空字符串的记录

        // 查询所有相关记录
        List<InspectionRecord> allTasks = recordMapper.selectList(queryWrapper);

        // 分组统计：按巡检人分组，统计非空巡检内容的数量
        Map<String, Integer> result = new HashMap<>();

        // 使用Java Stream进行分组统计
        Map<String, List<InspectionRecord>> tasksByInspector = allTasks.stream()
                .filter(task -> task.getInspectionBy() != null && !task.getInspectionBy().isEmpty())
                .collect(Collectors.groupingBy(InspectionRecord::getInspectionBy));

        // 统计每个巡检人的有效巡检内容数量
        for (Map.Entry<String, List<InspectionRecord>> entry : tasksByInspector.entrySet()) {
            String inspector = entry.getKey();
            long count = entry.getValue().stream()
                    .filter(task -> task.getInspectionContent() != null && !task.getInspectionContent().isEmpty())
                    .count();

            result.put(inspector, (int) count);
        }

        return result;
    }

    //驾驶舱---巡检任务完成率分析
    @Override
    public Map<String, Object> getMonthlyTaskStats() {
        // 1. 执行SQL查询获取原始数据
        List<Map<String, Object>> rawData = recordMapper.selectMonthlyStats();

        // 调试：打印原始数据
        System.out.println("原始查询数据: " + rawData);

        // 2. 创建月份映射表 (1-12月)
        Map<Integer, Map<String, Object>> monthMap = new TreeMap<>();
        for (int month = 1; month <= 12; month++) {
            Map<String, Object> monthData = new HashMap<>();
            monthData.put("completedCount", 0);
            monthData.put("uncompletedCount", 0);
            monthData.put("completeRate", BigDecimal.ZERO); // 改为数值类型
            monthMap.put(month, monthData);
        }

        // 3. 处理查询结果 - 修复字段名大小写问题
        for (Map<String, Object> row : rawData) {
            try {
                // 安全获取月份
                Object monthObj = row.get("month");
                int month;

                if (monthObj instanceof Integer) {
                    month = (Integer) monthObj;
                } else if (monthObj instanceof Double) {
                    month = ((Double) monthObj).intValue();
                } else if (monthObj instanceof Long) {
                    month = ((Long) monthObj).intValue();
                } else {
                    month = Integer.parseInt(monthObj.toString());
                }

                // 关键修复：使用正确的小写字段名
                Object totalObj = row.get("totalcount");        // 改为小写
                Object completedObj = row.get("completedcount"); // 改为小写

                Long total = convertToLong(totalObj);
                Long completed = convertToLong(completedObj);
                Long uncompleted = total - completed;

                // 调试信息
                System.out.println("处理月份 " + month + ": total=" + total + ", completed=" + completed + ", uncompleted=" + uncompleted);

                // 计算完成率 - 改为数值类型
                BigDecimal completeRate = BigDecimal.ZERO;
                if (total > 0) {
                    double rate = completed * 100.0 / total;
                    completeRate = BigDecimal.valueOf(rate).setScale(2, RoundingMode.HALF_UP);
                }

                // 更新月份数据
                if (month >= 1 && month <= 12) {
                    Map<String, Object> monthData = monthMap.get(month);
                    monthData.put("completedCount", completed.intValue());
                    monthData.put("uncompletedCount", uncompleted.intValue());
                    monthData.put("completeRate", completeRate);

                    System.out.println("更新月份 " + month + " 数据: " + monthData);
                }

            } catch (Exception e) {
                System.err.println("处理行数据时出错: " + row);
                e.printStackTrace();
            }
        }

        // 4. 构建返回结果
        Map<String, Object> result = new LinkedHashMap<>();

        // X轴: 月份列表
        List<String> xAxis = IntStream.rangeClosed(1, 12)
                .mapToObj(month -> month + "月")
                .collect(Collectors.toList());
        result.put("xAxis", xAxis);

        // Y轴数据序列
        List<BigDecimal> completeRates = new ArrayList<>(); // 改为BigDecimal类型
        List<Integer> completedCounts = new ArrayList<>();
        List<Integer> uncompletedCounts = new ArrayList<>();

        for (int month = 1; month <= 12; month++) {
            Map<String, Object> monthData = monthMap.get(month);
            completeRates.add((BigDecimal) monthData.get("completeRate"));
            completedCounts.add((Integer) monthData.get("completedCount"));
            uncompletedCounts.add((Integer) monthData.get("uncompletedCount"));
        }

        //完成率
        result.put("completeRates", completeRates);
        //已完成
        result.put("completedCounts", completedCounts);
        //未完成
        result.put("uncompletedCounts", uncompletedCounts);

        System.out.println("最终返回结果: " + result);

        return result;
    }

    /**
     * 安全转换为Long类型
     */
    private Long convertToLong(Object value) {
        if (value == null) {
            return 0L;
        }

        try {
            if (value instanceof Long) {
                return (Long) value;
            } else if (value instanceof Integer) {
                return ((Integer) value).longValue();
            } else if (value instanceof Double) {
                return ((Double) value).longValue();
            } else if (value instanceof BigDecimal) {
                return ((BigDecimal) value).longValue();
            } else {
                return Long.parseLong(value.toString());
            }
        } catch (Exception e) {
            System.err.println("转换数值失败: " + value + ", 类型: " + value.getClass());
            return 0L;
        }
    }

    //驾驶舱---巡检完成率+维修完成率
    @Override
    public Map<String, String> calculateCompletionRates() {
        Map<String, String> result = new HashMap<>();

        // 1. 计算巡检完成率
        result.put("XjCompletionRate", calculateInspectionCompletionRate());

        // 2. 计算维修完成率
        result.put("WxCompletionRate", calculateRepairCompletionRate());

        // 3. 计算巡检到位率
        result.put("XjAttendanceRate", calculateInspectionAttendanceRate());

        return result;
    }

    /**
     * 计算巡检完成率
     */
    private String calculateInspectionCompletionRate() {
        // 查询所有巡检任务数量
        QueryWrapper<InspectionRecord> totalWrapper = new QueryWrapper<>();
        Long totalTasks = recordMapper.selectCount(totalWrapper);

        // 查询已完成巡检任务数量（状态为1或6）
        QueryWrapper<InspectionRecord> completedWrapper = new QueryWrapper<>();
        completedWrapper.in("task_status", "1", "6");
        Long completedTasks = recordMapper.selectCount(completedWrapper);

        return calculateRate(completedTasks, totalTasks);
    }

    /**
     * 计算巡检到位率
     * 到位率 = (实际打卡时间不为空的条数) / 总条数
     */
    private String calculateInspectionAttendanceRate() {
        // 查询所有巡检任务数量
        QueryWrapper<InspectionRecord> totalWrapper = new QueryWrapper<>();
        Long totalTasks = recordMapper.selectCount(totalWrapper);

        // 查询实际打卡时间不为空的巡检任务数量
        QueryWrapper<InspectionRecord> attendedWrapper = new QueryWrapper<>();
        attendedWrapper.isNotNull("actual_start_time");
        Long attendedTasks = recordMapper.selectCount(attendedWrapper);

        return calculateRate(attendedTasks, totalTasks);
    }

    /**
     * 计算维修完成率
     */
    private String calculateRepairCompletionRate() {
        // 查询所有维修工单数量
        QueryWrapper<InspectionRepairWorkOrder> totalWrapper = new QueryWrapper<>();
        Long totalOrders = workOrderMapper.selectCount(totalWrapper);

        // 查询已完成维修工单数量（状态为2）
        QueryWrapper<InspectionRepairWorkOrder> completedWrapper = new QueryWrapper<>();
        completedWrapper.eq("work_order_state", "2");
        Long completedOrders = workOrderMapper.selectCount(completedWrapper);

        return calculateRate(completedOrders, totalOrders);
    }

    //驾驶舱---综合统计接口（上月办结率、上月完成率、巡检总里程、巡检完成率、巡检任务总数）
    @Override
    public Map<String, Object> getInspectionDashboardStats() {
        Map<String, Object> result = new LinkedHashMap<>();

        // 1. 上月办结率 (task_status为6)
        result.put("lastMonthCompletionRate", calculateLastMonthCompletionRate());

        // 2. 上月完成率 (task_status为1或6)
        result.put("lastMonthFinishRate", calculateLastMonthFinishRate());

        // 3. 巡检总里程 (mileage总和)
        result.put("totalMileage", calculateTotalMileage());

        // 4. 巡检完成率 (所有任务的完成率)
        result.put("inspectionCompletionRate", calculateOverallCompletionRate());

        // 5. 巡检任务总数
        result.put("totalInspectionTasks", getTotalInspectionTasks());

        return result;
    }

    /**
     * 计算上月办结率 (task_status为6)
     */
    private String calculateLastMonthCompletionRate() {
        // 获取上个月的开始和结束时间
        Map<String, Date> lastMonthRange = getLastMonthDateRange();
        Date startDate = lastMonthRange.get("startDate");
        Date endDate = lastMonthRange.get("endDate");

        // 查询上月总任务数
        QueryWrapper<InspectionRecord> totalWrapper = new QueryWrapper<>();
        totalWrapper.between("create_time", startDate, endDate);
        Long totalTasks = recordMapper.selectCount(totalWrapper);

        // 查询上月办结任务数 (task_status为6)
        QueryWrapper<InspectionRecord> completionWrapper = new QueryWrapper<>();
        completionWrapper.between("create_time", startDate, endDate)
                .eq("task_status", "6");
        Long completedTasks = recordMapper.selectCount(completionWrapper);

        return calculateRate(completedTasks, totalTasks);
    }

    /**
     * 计算上月完成率 (task_status为1或6)
     */
    private String calculateLastMonthFinishRate() {
        // 获取上个月的开始和结束时间
        Map<String, Date> lastMonthRange = getLastMonthDateRange();
        Date startDate = lastMonthRange.get("startDate");
        Date endDate = lastMonthRange.get("endDate");

        // 查询上月总任务数
        QueryWrapper<InspectionRecord> totalWrapper = new QueryWrapper<>();
        totalWrapper.between("create_time", startDate, endDate);
        Long totalTasks = recordMapper.selectCount(totalWrapper);

        // 查询上月完成任务数 (task_status为1或6)
        QueryWrapper<InspectionRecord> finishWrapper = new QueryWrapper<>();
        finishWrapper.between("create_time", startDate, endDate)
                .in("task_status", "1", "6");
        Long finishedTasks = recordMapper.selectCount(finishWrapper);

        return calculateRate(finishedTasks, totalTasks);
    }

    /**
     * 计算巡检总里程 (mileage总和)
     */
    private BigDecimal calculateTotalMileage() {
        QueryWrapper<InspectionTrajectory> wrapper = new QueryWrapper<>();
        wrapper.select("COALESCE(SUM(mileage), 0) as totalMileage");

        List<Map<String, Object>> result = trajectoryMapper.selectMaps(wrapper);
        if (result != null && !result.isEmpty()) {
            Object totalMileage = result.get(0).get("totalMileage");
            if (totalMileage != null) {
                return new BigDecimal(totalMileage.toString());
            }
        }
        return BigDecimal.ZERO;
    }

    /**
     * 计算整体巡检完成率
     */
    private String calculateOverallCompletionRate() {
        // 查询所有巡检任务数量
        QueryWrapper<InspectionRecord> totalWrapper = new QueryWrapper<>();
        Long totalTasks = recordMapper.selectCount(totalWrapper);

        // 查询已完成巡检任务数量（状态为1或6）
        QueryWrapper<InspectionRecord> completedWrapper = new QueryWrapper<>();
        completedWrapper.in("task_status", "1", "6");
        Long completedTasks = recordMapper.selectCount(completedWrapper);

        return calculateRate(completedTasks, totalTasks);
    }

    /**
     * 获取巡检任务总数
     */
    private Long getTotalInspectionTasks() {
        QueryWrapper<InspectionRecord> wrapper = new QueryWrapper<>();
        return recordMapper.selectCount(wrapper);
    }

    /**
     * 获取上个月的日期范围
     */
    private Map<String, Date> getLastMonthDateRange() {
        Map<String, Date> result = new HashMap<>();

        Calendar calendar = Calendar.getInstance();
        // 设置为当前月的第一天
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        // 减去一天，得到上个月的最后一天
        calendar.add(Calendar.DAY_OF_MONTH, -1);

        Date endDate = calendar.getTime();

        // 设置为上个月的第一天
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        Date startDate = calendar.getTime();

        result.put("startDate", startDate);
        result.put("endDate", endDate);

        return result;
    }

    /**
     * 计算百分比（返回数值字符串，不带%）
     * @param completedCount 完成数量
     * @param totalCount 总数
     * @return 百分比数值字符串
     */
    private String calculateRate(Long completedCount, Long totalCount) {
        if (totalCount == null || totalCount == 0) {
            return "0.00";
        }

        BigDecimal rate = BigDecimal.valueOf(completedCount * 100.0 / totalCount)
                .setScale(2, RoundingMode.HALF_UP);
        return rate.toString();
    }

    /**
     * 计算百分比（返回BigDecimal数值）
     * @param completedCount 完成数量
     * @param totalCount 总数
     * @return 百分比数值
     */
    private BigDecimal calculateRateAsBigDecimal(Long completedCount, Long totalCount) {
        if (totalCount == null || totalCount == 0) {
            return BigDecimal.ZERO;
        }

        return BigDecimal.valueOf(completedCount * 100.0 / totalCount)
                .setScale(2, RoundingMode.HALF_UP);
    }

    //驾驶舱---月度巡检维修任务统计
    @Override
    public Map<String, Object> getMonthlyInspectionRepairStats() {
        // 获取当前年份
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);

        // 1. 创建月份映射表 (1-12月)
        Map<Integer, Map<String, Integer>> monthMap = new TreeMap<>();
        for (int month = 1; month <= 12; month++) {
            Map<String, Integer> monthData = new HashMap<>();
            monthData.put("inspectionCount", 0);
            monthData.put("repairCount", 0);
            monthMap.put(month, monthData);
        }

        // 2. 统计巡检任务月度数据
        QueryWrapper<InspectionRecord> inspectionWrapper = new QueryWrapper<>();
        inspectionWrapper.apply("EXTRACT(YEAR FROM actual_start_time) = {0}", currentYear)
                .isNotNull("actual_start_time")
                .eq("del_flag", "0");

        List<InspectionRecord> inspectionRecords = recordMapper.selectList(inspectionWrapper);
        processInspectionData(inspectionRecords, monthMap);

        // 3. 统计维修任务月度数据
        QueryWrapper<InspectionRepairWorkOrder> repairWrapper = new QueryWrapper<>();
        repairWrapper.apply("EXTRACT(YEAR FROM actual_begin_time) = {0}", currentYear)
                .isNotNull("actual_begin_time");

        List<InspectionRepairWorkOrder> repairRecords = workOrderMapper.selectList(repairWrapper);
        processRepairData(repairRecords, monthMap);

        // 4. 构建返回结果
        Map<String, Object> result = new LinkedHashMap<>();

        // X轴: 月份列表
        List<String> months = IntStream.rangeClosed(1, 12)
                .mapToObj(month -> month + "月")
                .collect(Collectors.toList());
        result.put("months", months);

        // 巡检任务数量序列
        List<Integer> inspectionCounts = new ArrayList<>();
        // 维修任务数量序列
        List<Integer> repairCounts = new ArrayList<>();

        for (int month = 1; month <= 12; month++) {
            Map<String, Integer> monthData = monthMap.get(month);
            inspectionCounts.add(monthData.get("inspectionCount"));
            repairCounts.add(monthData.get("repairCount"));
        }

        result.put("inspectionCounts", inspectionCounts);
        result.put("repairCounts", repairCounts);

        System.out.println("月度巡检维修统计最终结果: " + result);

        return result;
    }

    /**
     * 处理巡检任务数据
     */
    private void processInspectionData(List<InspectionRecord> records, Map<Integer, Map<String, Integer>> monthMap) {
        if (records == null || records.isEmpty()) {
            return;
        }

        for (InspectionRecord record : records) {
            try {
                Date actualStartTime = record.getActualStartTime();
                if (actualStartTime != null) {
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(actualStartTime);
                    int month = cal.get(Calendar.MONTH) + 1; // Calendar月份从0开始

                    if (month >= 1 && month <= 12) {
                        Map<String, Integer> monthData = monthMap.get(month);
                        int currentCount = monthData.get("inspectionCount");
                        monthData.put("inspectionCount", currentCount + 1);

                        System.out.println("巡检任务 - 月份 " + month + " 计数: " + (currentCount + 1));
                    }
                }
            } catch (Exception e) {
                System.err.println("处理巡检任务数据时出错: " + record.getId());
                e.printStackTrace();
            }
        }
    }

    /**
     * 处理维修任务数据
     */
    private void processRepairData(List<InspectionRepairWorkOrder> records, Map<Integer, Map<String, Integer>> monthMap) {
        if (records == null || records.isEmpty()) {
            return;
        }

        for (InspectionRepairWorkOrder record : records) {
            try {
                Date actualBeginTime = record.getActualBeginTime();
                if (actualBeginTime != null) {
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(actualBeginTime);
                    int month = cal.get(Calendar.MONTH) + 1; // Calendar月份从0开始

                    if (month >= 1 && month <= 12) {
                        Map<String, Integer> monthData = monthMap.get(month);
                        int currentCount = monthData.get("repairCount");
                        monthData.put("repairCount", currentCount + 1);

                        System.out.println("维修任务 - 月份 " + month + " 计数: " + (currentCount + 1));
                    }
                }
            } catch (Exception e) {
                System.err.println("处理维修任务数据时出错: " + record.getId());
                e.printStackTrace();
            }
        }
    }

}