package org.jeecg.modules.inspection.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.inspection.entity.InspectionRecord;
import org.jeecg.modules.inspection.entity.InspectionRepairApply;
import org.jeecg.modules.inspection.entity.InspectionRepairWorkOrder;
import org.jeecg.modules.inspection.mapper.InspectionRecordMapper;
import org.jeecg.modules.inspection.mapper.InspectionRepairApplyMapper;
import org.jeecg.modules.inspection.mapper.InspectionRepairWorkOrderMapper;
import org.jeecg.modules.inspection.mapper.InspectionWaitRepairMapper;
import org.jeecg.modules.inspection.service.IInspectionAnalyzeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 巡检分析
 * @Author: jeecg-boot
 * @Date:   2025-08-20
 * @Version: V1.0
 */
@Service
@Slf4j
public class InspectionAnalyzeServiceImpl implements IInspectionAnalyzeService {

//    private static final Logger logger = LoggerFactory.getLogger(InspectionAnalyzeServiceImpl.class);

    @Autowired
    private InspectionRecordMapper recordMapper;

    @Autowired
    private InspectionRepairWorkOrderMapper workOrderMapper;

    @Autowired
    private InspectionRepairApplyMapper applyMapper;

    @Autowired
    private InspectionWaitRepairMapper waitRepairMapper;


    /**
     * 获取巡检指标统计（支持月度和日度查询）
     * @param startTime 开始时间(格式: yyyy-MM 或 yyyy-MM-dd)
     * @param endTime 结束时间(格式: yyyy-MM 或 yyyy-MM-dd)
     * @return 统计结果Map
     */
    @Override
    public Map<String, Object> getComprehensiveStats(String startTime, String endTime) {
        Map<String, Object> result = new HashMap<>();

        // 构建查询条件
        QueryWrapper<InspectionRecord> queryWrapper = new QueryWrapper<>();

        // 添加时间范围条件
        if (startTime != null && !startTime.isEmpty() && endTime != null && !endTime.isEmpty()) {
            try {
                // 判断时间格式并设置时间范围
                if (startTime.matches("\\d{4}-\\d{2}") && endTime.matches("\\d{4}-\\d{2}")) {
                    // 月度格式: YYYY-MM
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
                    Date startDate = sdf.parse(startTime);

                    // 将结束时间设置为该月最后一天
                    YearMonth endYearMonth = YearMonth.parse(endTime);
                    LocalDate endLocalDate = endYearMonth.atEndOfMonth();
                    Date endDate = java.sql.Date.valueOf(endLocalDate);

                    // 将结束时间设置为当天的最后一秒
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(endDate);
                    cal.set(Calendar.HOUR_OF_DAY, 23);
                    cal.set(Calendar.MINUTE, 59);
                    cal.set(Calendar.SECOND, 59);
                    endDate = cal.getTime();

                    queryWrapper.between("actual_start_time", startDate, endDate);

                } else if (startTime.matches("\\d{4}-\\d{2}-\\d{2}") && endTime.matches("\\d{4}-\\d{2}-\\d{2}")) {
                    // 日度格式: YYYY-MM-DD
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    Date startDate = sdf.parse(startTime);
                    Date endDate = sdf.parse(endTime);

                    // 将结束时间设置为当天的最后一秒
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(endDate);
                    cal.set(Calendar.HOUR_OF_DAY, 23);
                    cal.set(Calendar.MINUTE, 59);
                    cal.set(Calendar.SECOND, 59);
                    endDate = cal.getTime();

                    queryWrapper.between("actual_start_time", startDate, endDate);
                } else {
                    throw new RuntimeException("时间格式错误，请使用yyyy-MM或yyyy-MM-dd格式");
                }
            } catch (ParseException e) {
                throw new RuntimeException("时间格式错误，请使用yyyy-MM或yyyy-MM-dd格式");
            }
        }

        // 1. 查询所有记录
        List<InspectionRecord> allRecords = recordMapper.selectList(queryWrapper);

        // 2. 统计各项指标

        // 巡检未完成数（taskStatus：0、2、3、4）
        long uncompletedCount = allRecords.stream()
                .filter(record -> {
                    String status = record.getTaskStatus();
                    return "0".equals(status) || "2".equals(status) ||
                            "3".equals(status) || "4".equals(status);
                })
                .count();

        // 巡检完成数（taskStatus：1、6）
        long completedCount = allRecords.stream()
                .filter(record -> {
                    String status = record.getTaskStatus();
                    return "1".equals(status) || "6".equals(status);
                })
                .count();

        // 超时任务数（实际开始时间晚于计划开始时间）
        long timeoutCount = allRecords.stream()
                .filter(record ->
                        record.getActualStartTime() != null &&
                                record.getPlannedStartTime() != null &&
                                record.getActualStartTime().after(record.getPlannedStartTime())
                )
                .count();

        // 执行人数（统计巡检人inspectionBy数量，去重）
        long inspectorCount = allRecords.stream()
                .filter(record -> record.getInspectionBy() != null && !record.getInspectionBy().isEmpty())
                .map(InspectionRecord::getInspectionBy)
                .distinct()
                .count();

        // 转工单任务数（taskStatus为6）
        long transferWorkOrderCount = allRecords.stream()
                .filter(record -> "6".equals(record.getTaskStatus()))
                .count();

        // 任务总数
        int totalCount = allRecords.size();

        // 巡检完成率（已完成数/总数）
        BigDecimal completionRate = BigDecimal.ZERO;
        if (totalCount > 0) {
            completionRate = BigDecimal.valueOf(completedCount * 100.0 / totalCount)
                    .setScale(2, RoundingMode.HALF_UP);
        }

        // 组装结果
        result.put("totalCount", totalCount);
        result.put("uncompletedCount", uncompletedCount);
        result.put("completedCount", completedCount);
        result.put("timeoutCount", timeoutCount);
        result.put("inspectorCount", inspectorCount);
        result.put("transferWorkOrderCount", transferWorkOrderCount);
        result.put("completionRate", completionRate);

//        // 添加时间范围信息
//        result.put("startTime", startTime);
//        result.put("endTime", endTime);
//
//        // 添加时间范围类型
//        if (startTime != null && endTime != null) {
//            if (startTime.matches("\\d{4}-\\d{2}") && endTime.matches("\\d{4}-\\d{2}")) {
//                result.put("rangeType", "MONTHLY");
//            } else {
//                result.put("rangeType", "DAILY");
//            }
//        } else {
//            result.put("rangeType", "ALL");
//        }

        return result;
    }


    /**
     * 巡检任务趋势
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计结果列表
     */
    @Override
    public Map<String, Object> getMonthlyTaskStats(String startTime, String endTime) {
        // 1. 验证和处理时间参数
        TimeRangeType rangeType = validateAndDetermineRangeType(startTime, endTime);

        Date startDate = convertToStartDate(startTime, rangeType);
        Date endDate = convertToEndDate(endTime, rangeType);

        // 2. 执行SQL查询获取原始数据
        List<Map<String, Object>> rawData = recordMapper.selectStatsByTimeRange(
                startDate,
                endDate,
                rangeType.toString()
        );

        // 3. 生成时间轴
        List<String> timeAxis = generateTimeAxis(startTime, endTime, rangeType);

        // 4. 创建时间点映射表
        Map<String, Map<String, Object>> timePointMap = new LinkedHashMap<>();
        for (String timePoint : timeAxis) {
            Map<String, Object> data = new HashMap<>();
            data.put("completedCount", 0);
            data.put("uncompletedCount", 0); // 新增未完成数量
            data.put("completeRate", "0.00"); // 不带百分号
            timePointMap.put(timePoint, data);
        }

        // 5. 处理查询结果
        for (Map<String, Object> row : rawData) {
            String timePeriod;
            if (rangeType == TimeRangeType.MONTHLY) {
                // PostgreSQL返回的是Integer类型
                Integer year = (Integer) row.get("year");
                Integer month = (Integer) row.get("month");
                timePeriod = String.format("%d-%02d", year, month);
            } else {
                // 日度数据直接使用字符串
                timePeriod = (String) row.get("day");
            }

            // 处理可能的字段名大小写问题和数据类型问题
            Long total = 0L;
            Long completed = 0L;

            // 尝试不同可能的字段名
            if (row.containsKey("totalcount")) {
                total = ((Number) row.get("totalcount")).longValue();
            } else if (row.containsKey("totalCount")) {
                total = ((Number) row.get("totalCount")).longValue();
            }

            if (row.containsKey("completedcount")) {
                completed = ((Number) row.get("completedcount")).longValue();
            } else if (row.containsKey("completedCount")) {
                completed = ((Number) row.get("completedCount")).longValue();
            }

            // 计算未完成数量
            Long uncompleted = total - completed;

            // 计算完成率 (保留两位小数，不带百分号)
            String completeRate = "0.00";
            if (total > 0) {
                double rate = completed * 100.0 / total;
                completeRate = String.format("%.2f", rate); // 去掉百分号
            }

            Map<String, Object> timeData = timePointMap.get(timePeriod);
            timeData.put("completedCount", completed.intValue());
            timeData.put("uncompletedCount", uncompleted.intValue()); // 存储未完成数量
            timeData.put("completeRate", completeRate); // 存储不带百分号的完成率
        }

        // 6. 构建返回结果
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("xAxis", timeAxis);

        List<String> completeRates = new ArrayList<>();
        List<Integer> completedCounts = new ArrayList<>();
        List<Integer> uncompletedCounts = new ArrayList<>(); // 新增未完成数量列表

        for (String timePoint : timeAxis) {
            Map<String, Object> timeData = timePointMap.get(timePoint);
            completeRates.add((String) timeData.get("completeRate")); // 获取不带百分号的完成率
            completedCounts.add((Integer) timeData.get("completedCount"));
            uncompletedCounts.add((Integer) timeData.get("uncompletedCount")); // 获取未完成数量
        }

        result.put("completeRates", completeRates);
        result.put("completedCounts", completedCounts);
        result.put("uncompletedCounts", uncompletedCounts); // 添加未完成数量列表
        result.put("rangeType", rangeType.toString());
        return result;
    }


    /**
     * 验证时间参数并确定范围类型
     */
    private TimeRangeType validateAndDetermineRangeType(String startTime, String endTime) {
        if (startTime == null || endTime == null) {
            // 默认查询所有数据，不限制时间范围
            return TimeRangeType.MONTHLY;
        }

        // 检查时间格式并确定范围类型
        if (startTime.matches("\\d{4}-\\d{2}") && endTime.matches("\\d{4}-\\d{2}")) {
            return TimeRangeType.MONTHLY;
        } else if (startTime.matches("\\d{4}-\\d{2}-\\d{2}") && endTime.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return TimeRangeType.DAILY;
        } else {
            throw new IllegalArgumentException("时间格式不正确，请使用 yyyy-MM 或 yyyy-MM-dd 格式");
        }
    }

    /**
     * 转换为开始日期
     */
    private Date convertToStartDate(String timeStr, TimeRangeType rangeType) {
        try {
            SimpleDateFormat sdf;
            if (rangeType == TimeRangeType.MONTHLY) {
                sdf = new SimpleDateFormat("yyyy-MM");
                return sdf.parse(timeStr);
            } else {
                sdf = new SimpleDateFormat("yyyy-MM-dd");
                return sdf.parse(timeStr);
            }
        } catch (ParseException e) {
            throw new IllegalArgumentException("开始时间格式错误");
        }
    }

    /**
     * 转换为结束日期
     */
    private Date convertToEndDate(String timeStr, TimeRangeType rangeType) {
        try {
            SimpleDateFormat sdf;
            Date date;
            if (rangeType == TimeRangeType.MONTHLY) {
                sdf = new SimpleDateFormat("yyyy-MM");
                date = sdf.parse(timeStr);
                // 设置为该月最后一天
                Calendar cal = Calendar.getInstance();
                cal.setTime(date);
                cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
                cal.set(Calendar.HOUR_OF_DAY, 23);
                cal.set(Calendar.MINUTE, 59);
                cal.set(Calendar.SECOND, 59);
                return cal.getTime();
            } else {
                sdf = new SimpleDateFormat("yyyy-MM-dd");
                date = sdf.parse(timeStr);
                // 设置为当天最后一秒
                Calendar cal = Calendar.getInstance();
                cal.setTime(date);
                cal.set(Calendar.HOUR_OF_DAY, 23);
                cal.set(Calendar.MINUTE, 59);
                cal.set(Calendar.SECOND, 59);
                return cal.getTime();
            }
        } catch (ParseException e) {
            throw new IllegalArgumentException("结束时间格式错误");
        }
    }

    /**
     * 生成时间轴
     */
    private List<String> generateTimeAxis(String startTime, String endTime, TimeRangeType rangeType) {
        List<String> timeAxis = new ArrayList<>();

        if (startTime == null || endTime == null) {
            // 如果没有提供时间范围，返回空时间轴
            return timeAxis;
        }

        if (rangeType == TimeRangeType.MONTHLY) {
            // 月度时间轴
            YearMonth start = YearMonth.parse(startTime);
            YearMonth end = YearMonth.parse(endTime);

            long monthsBetween = ChronoUnit.MONTHS.between(start, end) + 1;

            for (int i = 0; i < monthsBetween; i++) {
                YearMonth current = start.plusMonths(i);
                timeAxis.add(current.format(DateTimeFormatter.ofPattern("yyyy-MM")));
            }
        } else {
            // 日度时间轴
            LocalDate start = LocalDate.parse(startTime);
            LocalDate end = LocalDate.parse(endTime);

            long daysBetween = ChronoUnit.DAYS.between(start, end) + 1;

            for (int i = 0; i < daysBetween; i++) {
                LocalDate current = start.plusDays(i);
                timeAxis.add(current.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            }
        }

        return timeAxis;
    }

    /**
     * 时间范围类型枚举
     */
    private enum TimeRangeType {
        MONTHLY, DAILY,ALL
    }


    /**
     * 巡检任务统计表
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计结果列表
     */
    @Override
    public List<InspectionRecord> getStatsByInspector(String startTime, String endTime) {
        List<InspectionRecord> result = new ArrayList<>();

        // 处理时间参数
        Date startDate = null;
        Date endDate = null;
        TimeRangeType rangeType = TimeRangeType.ALL; // 默认查询所有

        if (startTime != null && endTime != null) {
            rangeType = determineRangeType(startTime, endTime);

            try {
                if (rangeType == TimeRangeType.MONTHLY) {
                    // 月度格式: YYYY-MM
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
                    startDate = sdf.parse(startTime);

                    // 将结束时间设置为该月最后一天
                    YearMonth endYearMonth = YearMonth.parse(endTime);
                    LocalDate endLocalDate = endYearMonth.atEndOfMonth();
                    endDate = java.sql.Date.valueOf(endLocalDate);

                    // 将结束时间设置为当天的最后一秒
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(endDate);
                    cal.set(Calendar.HOUR_OF_DAY, 23);
                    cal.set(Calendar.MINUTE, 59);
                    cal.set(Calendar.SECOND, 59);
                    endDate = cal.getTime();
                } else if (rangeType == TimeRangeType.DAILY) {
                    // 日度格式: YYYY-MM-DD
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    startDate = sdf.parse(startTime);
                    endDate = sdf.parse(endTime);

                    // 将结束时间设置为当天的最后一秒
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(endDate);
                    cal.set(Calendar.HOUR_OF_DAY, 23);
                    cal.set(Calendar.MINUTE, 59);
                    cal.set(Calendar.SECOND, 59);
                    endDate = cal.getTime();
                }
            } catch (ParseException e) {
                throw new IllegalArgumentException("时间格式错误，请使用 yyyy-MM 或 yyyy-MM-dd 格式");
            }
        }

        // 执行SQL查询
        List<Map<String, Object>> rawData = recordMapper.selectStatsByInspector(startDate, endDate);

        // 处理查询结果
        for (Map<String, Object> row : rawData) {
            InspectionRecord dto = new InspectionRecord();

            // 设置基本字段
            dto.setInspectionId((String) row.get("inspection_id"));
            dto.setInspectionBy((String) row.get("inspection_by"));
            dto.setInspectionDeptName((String) row.get("inspection_dept_name"));

            // 设置统计字段
            Long totalCount = row.get("total_count") != null ? ((Number) row.get("total_count")).longValue() : 0L;
            Long completedCount = row.get("completed_count") != null ? ((Number) row.get("completed_count")).longValue() : 0L;
            Long uncompletedCount = row.get("uncompleted_count") != null ? ((Number) row.get("uncompleted_count")).longValue() : 0L;
            Long timeoutCount = row.get("timeout_count") != null ? ((Number) row.get("timeout_count")).longValue() : 0L;
            Long transferOrderCount = row.get("transfer_order_count") != null ? ((Number) row.get("transfer_order_count")).longValue() : 0L;
            Double totalInspectionHours = row.get("total_inspection_hours") != null ? ((Number) row.get("total_inspection_hours")).doubleValue() : 0.0;

            dto.setCompletedCount(completedCount.intValue());
            dto.setUncompletedCount(uncompletedCount.intValue());
            dto.setTimeoutCount(timeoutCount.intValue());
            dto.setTransferOrderCount(transferOrderCount.intValue());

            // 设置巡检时长（小时）
            dto.setTotalInspectionHours(BigDecimal.valueOf(totalInspectionHours).setScale(2, RoundingMode.HALF_UP));

            // 计算完成率
            String completionRate = "0.00";
            if (totalCount > 0) {
                BigDecimal rate = BigDecimal.valueOf(completedCount * 100.0 / totalCount)
                        .setScale(2, RoundingMode.HALF_UP);
                completionRate = String.valueOf(rate);
            }
            dto.setCompletionRate(completionRate);

            result.add(dto);
        }

        return result;
    }

    /**
     * 确定时间范围类型
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 时间范围类型
     */
    private TimeRangeType determineRangeType(String startTime, String endTime) {
        // 检查时间格式
        if (startTime.matches("\\d{4}-\\d{2}") && endTime.matches("\\d{4}-\\d{2}")) {
            return TimeRangeType.MONTHLY;
        } else if (startTime.matches("\\d{4}-\\d{2}-\\d{2}") && endTime.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return TimeRangeType.DAILY;
        } else {
            throw new IllegalArgumentException("时间格式不正确，请使用 yyyy-MM 或 yyyy-MM-dd 格式");
        }
    }


    /**
     * 维修工单状态
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 时间范围类型
     */
    @Override
    public Map<String, Object> getWorkOrderStatePercentages(String startTime, String endTime) {
        Map<String, Object> result = new HashMap<>();

        // 1. 处理时间参数
        TimeRangeType rangeType = determineRangeType(startTime, endTime);
        Date startDate = null;
        Date endDate = null;

        if (startTime != null && endTime != null) {
            try {
                if (rangeType == TimeRangeType.MONTHLY) {
                    // 月度格式: YYYY-MM
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
                    startDate = sdf.parse(startTime);

                    // 将结束时间设置为该月最后一天
                    YearMonth endYearMonth = YearMonth.parse(endTime);
                    LocalDate endLocalDate = endYearMonth.atEndOfMonth();
                    endDate = java.sql.Date.valueOf(endLocalDate);

                    // 将结束时间设置为当天的最后一秒
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(endDate);
                    cal.set(Calendar.HOUR_OF_DAY, 23);
                    cal.set(Calendar.MINUTE, 59);
                    cal.set(Calendar.SECOND, 59);
                    endDate = cal.getTime();
                } else if (rangeType == TimeRangeType.DAILY) {
                    // 日度格式: YYYY-MM-DD
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    startDate = sdf.parse(startTime);
                    endDate = sdf.parse(endTime);

                    // 将结束时间设置为当天的最后一秒
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(endDate);
                    cal.set(Calendar.HOUR_OF_DAY, 23);
                    cal.set(Calendar.MINUTE, 59);
                    cal.set(Calendar.SECOND, 59);
                    endDate = cal.getTime();
                }
            } catch (ParseException e) {
                throw new IllegalArgumentException("时间格式错误，请使用 yyyy-MM 或 yyyy-MM-dd 格式");
            }
        }

        // 2. 统计维修工单的三种状态
        QueryWrapper<InspectionRepairWorkOrder> workOrderWrapper = new QueryWrapper<>();
        if (startDate != null && endDate != null) {
            workOrderWrapper.between("actual_begin_time", startDate, endDate);
        }

        List<InspectionRepairWorkOrder> allWorkOrders = workOrderMapper.selectList(workOrderWrapper);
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

        // 3. 统计维修申请单的待审核数量
        QueryWrapper<InspectionRepairApply> applyWrapper = new QueryWrapper<>();
        applyWrapper.eq("apply_state", "0"); // 状态为0:待审核

        if (startDate != null && endDate != null) {
            applyWrapper.between("apply_date", startDate, endDate);
        }

        int pendingReviewCount = Math.toIntExact(applyMapper.selectCount(applyWrapper));

        // 查询所有维修申请单数量
        QueryWrapper<InspectionRepairApply> totalApplyWrapper = new QueryWrapper<>();
        if (startDate != null && endDate != null) {
            totalApplyWrapper.between("apply_date", startDate, endDate);
        }
        int totalApplyCount = Math.toIntExact(applyMapper.selectCount(totalApplyWrapper));

        // 4. 计算百分比和数量
        result.put("dwx", formatPercentage(pending, totalWorkOrders));  // 待维修率
        result.put("dwxCount", pending);                                // 待维修数量
        result.put("wxz", formatPercentage(repairing, totalWorkOrders)); // 维修中率
        result.put("wxzCount", repairing);                              // 维修中数量
        result.put("ywc", formatPercentage(completed, totalWorkOrders)); // 已完成率
        result.put("ywcCount", completed);                              // 已完成数量
        result.put("dsh", formatPercentage(pendingReviewCount, totalApplyCount)); // 待审核率
        result.put("dshCount", pendingReviewCount);                     // 待审核数量

        // 添加总数
        result.put("totalWorkOrders", totalWorkOrders);                 // 工单总数
        result.put("totalApplyCount", totalApplyCount);                 // 申请单总数

        // 添加时间范围信息
//        result.put("startTime", startTime);
//        result.put("endTime", endTime);
//        result.put("rangeType", rangeType.toString());

        return result;
    }

    /**
     * 计算并格式化百分比
     * @param count 状态数量
     * @param total 总数
     * @return 格式化后的百分比字符串
     */
    private Object formatPercentage(int count, int total) {
        if (total == 0) return "0.00";

        BigDecimal percentage = BigDecimal.valueOf(count * 100.0 / total)
                .setScale(2, RoundingMode.HALF_UP);
        return percentage;
    }

    /**
     * 故障类型
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 格式化后的百分比字符串
     */
    @Override
    public Map<String, Object> getTaskSourceStatsMap(String startTime, String endTime, String queryType) {
        // 处理时间范围
        String startDate;
        String endDate;

        if ("month".equals(queryType)) {
            // 按月查询处理 - 将 YYYY-MM 转换为完整的日期格式
            startDate = formatMonthToStartDate(startTime);
            endDate = formatMonthToEndDate(endTime);
        } else {
            // 按日查询处理 - 直接使用 YYYY-MM-DD 格式
            startDate = startTime;
            endDate = endTime;
        }

        Map<String, Object> xjsb = waitRepairMapper.getFxXj(startDate, endDate);
        Map<String, Object> yhsb = waitRepairMapper.getFxYh(startDate, endDate);
        Map<String, Object> wxsb = waitRepairMapper.getFxWx(startDate, endDate);
        Map<String, Object> gcsb = waitRepairMapper.getFxGc(startDate, endDate);

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("xjsb", xjsb);
        resultMap.put("yhsb", yhsb);
        resultMap.put("wxsb", wxsb);
        resultMap.put("gcsb", gcsb);

        return resultMap;
    }

    // 将 YYYY-MM 格式转换为该月的第一天
    private String formatMonthToStartDate(String month) {
        try {
            // 解析年月字符串，例如 "2025-05"
            String[] parts = month.split("-");
            int year = Integer.parseInt(parts[0]);
            int monthValue = Integer.parseInt(parts[1]);

            // 返回该月的第一天
            return String.format("%04d-%02d-01", year, monthValue);
        } catch (Exception e) {
            // 如果解析失败，返回当前月的第一天作为默认值
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int monthValue = calendar.get(Calendar.MONTH) + 1;
            return String.format("%04d-%02d-01", year, monthValue);
        }
    }

    // 将 YYYY-MM 格式转换为该月的最后一天
    private String formatMonthToEndDate(String month) {
        try {
            // 解析年月字符串，例如 "2025-05"
            String[] parts = month.split("-");
            int year = Integer.parseInt(parts[0]);
            int monthValue = Integer.parseInt(parts[1]);

            // 获取该月的最后一天
            Calendar calendar = Calendar.getInstance();
            calendar.set(year, monthValue - 1, 1); // 月份从0开始，所以减1
            int lastDay = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);

            // 返回该月的最后一天
            return String.format("%04d-%02d-%02d", year, monthValue, lastDay);
        } catch (Exception e) {
            // 如果解析失败，返回当前月的最后一天作为默认值
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int monthValue = calendar.get(Calendar.MONTH) + 1;
            int lastDay = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
            return String.format("%04d-%02d-%02d", year, monthValue, lastDay);
        }
    }

    // 确保这个方法返回 YYYY-MM-DD 格式的日期
    private String getDayOfMonth(String yearMonth) {
        // 解析年月字符串，例如 "2025-05"
        String[] parts = yearMonth.split("-");
        int year = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]);

        // 获取该月的最后一天
        Calendar calendar = Calendar.getInstance();
        calendar.set(year, month - 1, 1); // 月份从0开始，所以减1
        int lastDay = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);

        // 返回格式化的日期字符串
        return String.format("%04d-%02d-%02d", year, month, lastDay);
    }

    // 辅助方法：获取某月的最后一天
    private String getLastDayOfMonth(String yearMonth) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
            Date date = sdf.parse(yearMonth);
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));

            SimpleDateFormat resultFormat = new SimpleDateFormat("yyyy-MM-dd");
            return resultFormat.format(calendar.getTime());
        } catch (Exception e) {
            // 如果解析失败，返回默认值（当月最后一天）
            Calendar calendar = Calendar.getInstance();
            calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));

            SimpleDateFormat resultFormat = new SimpleDateFormat("yyyy-MM-dd");
            return resultFormat.format(calendar.getTime());
        }
    }

    /**
     * 维修工单趋势分析
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 格式化后的百分比字符串
     */
    @Override
    public Map<String, Object> calculateCompletionRateTrend(String startTime, String endTime, String queryType) {
        // 处理时间范围
        String startDate;
        String endDate;

        if ("month".equals(queryType)) {
            // 按月查询处理
            startDate = startTime + "-01 00:00:00";
            endDate = getLastDayOfMonth(endTime) + " 23:59:59";
        } else {
            // 按日查询处理
            startDate = startTime + " 00:00:00";
            endDate = endTime + " 23:59:59";
        }

        // 生成X轴数据
        List<String> xAxis = generateXAxisData(startTime, endTime, queryType);

        // 准备结果集
        Map<String, Object> result = new HashMap<>();
        result.put("xAxis", xAxis);

        // 准备Y轴数据
        List<BigDecimal> completionRates = new ArrayList<>();
        List<Long> completedCounts = new ArrayList<>();
        List<Long> uncompletedCounts = new ArrayList<>();

        // 根据查询类型统计每个时间点的数据
        if ("month".equals(queryType)) {
            // 按月统计
            for (String month : xAxis) {
                // 获取该月的开始和结束时间
                String monthStart = month + "-01 00:00:00";
                String monthEnd = getLastDayOfMonth(month) + " 23:59:59";

                // 统计该月实际开始的工单数量
                QueryWrapper<InspectionRepairWorkOrder> startedWrapper = new QueryWrapper<>();
                startedWrapper.between("actual_begin_time", monthStart, monthEnd);
                Long startedCount = workOrderMapper.selectCount(startedWrapper);

                // 统计该月实际完成的工单数量（状态为2）
                QueryWrapper<InspectionRepairWorkOrder> completedWrapper = new QueryWrapper<>();
                completedWrapper.between("actual_begin_time", monthStart, monthEnd)
                        .eq("work_order_state", "2");
                Long completedCount = workOrderMapper.selectCount(completedWrapper);

                // 计算未完成数量
                Long uncompletedCount = startedCount - completedCount;

                // 计算完成率
                BigDecimal rate = BigDecimal.ZERO;
                if (startedCount != null && startedCount > 0) {
                    rate = BigDecimal.valueOf(completedCount * 100.0 / startedCount)
                            .setScale(2, RoundingMode.HALF_UP);
                }

                completionRates.add(rate);
                completedCounts.add(completedCount);
                uncompletedCounts.add(uncompletedCount);
            }
        } else {
            // 按日统计
            for (String day : xAxis) {
                // 获取该日的开始和结束时间
                String dayStart = day + " 00:00:00";
                String dayEnd = day + " 23:59:59";

                // 统计该日实际开始的工单数量
                QueryWrapper<InspectionRepairWorkOrder> startedWrapper = new QueryWrapper<>();
                startedWrapper.between("actual_begin_time", dayStart, dayEnd);
                Long startedCount = workOrderMapper.selectCount(startedWrapper);

                // 统计该日实际完成的工单数量（状态为2）
                QueryWrapper<InspectionRepairWorkOrder> completedWrapper = new QueryWrapper<>();
                completedWrapper.between("actual_begin_time", dayStart, dayEnd)
                        .eq("work_order_state", "2");
                Long completedCount = workOrderMapper.selectCount(completedWrapper);

                // 计算未完成数量
                Long uncompletedCount = startedCount - completedCount;

                // 计算完成率
                BigDecimal rate = BigDecimal.ZERO;
                if (startedCount != null && startedCount > 0) {
                    rate = BigDecimal.valueOf(completedCount * 100.0 / startedCount)
                            .setScale(2, RoundingMode.HALF_UP);
                }

                completionRates.add(rate);
                completedCounts.add(completedCount);
                uncompletedCounts.add(uncompletedCount);
            }
        }

        // 格式化完成率为百分比字符串
        List<String> completionRatePercent = completionRates.stream()
                .map(rate -> rate + "")
                .collect(Collectors.toList());

        // 添加Y轴数据到结果集
        result.put("completionRate", completionRatePercent);
        result.put("completedCount", completedCounts);
        result.put("uncompletedCount", uncompletedCounts);

        return result;
    }

    // 生成X轴数据
    private List<String> generateXAxisData(String startTime, String endTime, String queryType) {
        List<String> xAxis = new ArrayList<>();

        try {
            if ("month".equals(queryType)) {
                // 生成月份列表
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
                Date startDate = sdf.parse(startTime);
                Date endDate = sdf.parse(endTime);

                Calendar calendar = Calendar.getInstance();
                calendar.setTime(startDate);

                while (!calendar.getTime().after(endDate)) {
                    xAxis.add(sdf.format(calendar.getTime()));
                    calendar.add(Calendar.MONTH, 1);
                }
            } else {
                // 生成日期列表
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                Date startDate = sdf.parse(startTime);
                Date endDate = sdf.parse(endTime);

                Calendar calendar = Calendar.getInstance();
                calendar.setTime(startDate);

                while (!calendar.getTime().after(endDate)) {
                    xAxis.add(sdf.format(calendar.getTime()));
                    calendar.add(Calendar.DAY_OF_MONTH, 1);
                }
            }
        } catch (ParseException e) {
            log.error("生成X轴数据失败", e);
            // 如果解析失败，返回空列表或默认值
        }

        return xAxis;
    }

    /**
     * 工单指标
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 格式化后的百分比字符串
     */
    @Override
    public Map<String, Object> getWorkOrderCompletionStats(String startTime, String endTime) {
        Map<String, Object> result = new HashMap<>();

        // 1. 处理时间参数
        TimeRangeType rangeType = determineRangeType(startTime, endTime);
        Date startDate = null;
        Date endDate = null;

        if (startTime != null && endTime != null) {
            try {
                if (rangeType == TimeRangeType.MONTHLY) {
                    // 月度格式: YYYY-MM
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
                    startDate = sdf.parse(startTime);

                    // 将结束时间设置为该月最后一天
                    YearMonth endYearMonth = YearMonth.parse(endTime);
                    LocalDate endLocalDate = endYearMonth.atEndOfMonth();
                    endDate = java.sql.Date.valueOf(endLocalDate);

                    // 将结束时间设置为当天的最后一秒
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(endDate);
                    cal.set(Calendar.HOUR_OF_DAY, 23);
                    cal.set(Calendar.MINUTE, 59);
                    cal.set(Calendar.SECOND, 59);
                    endDate = cal.getTime();
                } else if (rangeType == TimeRangeType.DAILY) {
                    // 日度格式: YYYY-MM-DD
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    startDate = sdf.parse(startTime);
                    endDate = sdf.parse(endTime);

                    // 将结束时间设置为当天的最后一秒
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(endDate);
                    cal.set(Calendar.HOUR_OF_DAY, 23);
                    cal.set(Calendar.MINUTE, 59);
                    cal.set(Calendar.SECOND, 59);
                    endDate = cal.getTime();
                }
            } catch (ParseException e) {
                throw new IllegalArgumentException("时间格式错误，请使用 yyyy-MM 或 yyyy-MM-dd 格式");
            }
        }

        // 2. 构建查询条件
        QueryWrapper<InspectionRepairWorkOrder> queryWrapper = new QueryWrapper<>();
        if (startDate != null && endDate != null) {
            queryWrapper.between("actual_begin_time", startDate, endDate);
        }

        // 3. 查询所有工单
        List<InspectionRepairWorkOrder> allWorkOrders = workOrderMapper.selectList(queryWrapper);
        int totalOrders = allWorkOrders.size();

        // 4. 统计各项指标
        int uncompletedCount = 0;
        int completedCount = 0;
        int timeoutCount = 0;
        Set<String> assigneeSet = new HashSet<>();

        for (InspectionRepairWorkOrder order : allWorkOrders) {
            String state = order.getWorkOrderState();

            // 统计未完成和已完成数量
            if ("0".equals(state) || "1".equals(state)) {
                uncompletedCount++;
            } else if ("2".equals(state)) {
                completedCount++;
            }

            // 统计超时工单
            if (order.getPlanBeginTime() != null && order.getActualBeginTime() != null &&
                    order.getActualBeginTime().after(order.getPlanBeginTime())) {
                timeoutCount++;
            }

            // 收集执行人
            if (order.getAssignBy() != null && !order.getAssignBy().isEmpty()) {
                assigneeSet.add(order.getAssignBy());
            }
        }

        // 5. 计算完成率
        String completionRate = "0.00";
        if (totalOrders > 0) {
            BigDecimal rate = BigDecimal.valueOf(completedCount * 100.0 / totalOrders)
                    .setScale(2, RoundingMode.HALF_UP);
            completionRate = rate + "";
        }

        // 6. 组装结果
        result.put("totalOrders", totalOrders);              // 工单总数
        result.put("uncompletedCount", uncompletedCount);    // 未完成工单数
        result.put("completedCount", completedCount);        // 已完成工单数
        result.put("timeoutCount", timeoutCount);            // 超时工单数
        result.put("assigneeCount", assigneeSet.size());     // 执行人数
        result.put("completionRate", completionRate);        // 工单完成率

//        // 添加时间范围信息
//        result.put("startTime", startTime);
//        result.put("endTime", endTime);
//        result.put("rangeType", rangeType.toString());

        return result;
    }

    /**
     * 维修工单统计表
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 格式化后的百分比字符串
     */
    @Override
    public List<InspectionRepairWorkOrder> getStatsByRepairPerson(String startTime, String endTime) {
        List<InspectionRepairWorkOrder> result = new ArrayList<>();

        // 1. 处理时间参数
        TimeRangeType rangeType = determineRangeType(startTime, endTime);
        Date startDate = null;
        Date endDate = null;

        if (startTime != null && endTime != null) {
            try {
                if (rangeType == TimeRangeType.MONTHLY) {
                    // 月度格式: YYYY-MM
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
                    startDate = sdf.parse(startTime);

                    // 将结束时间设置为该月最后一天
                    YearMonth endYearMonth = YearMonth.parse(endTime);
                    LocalDate endLocalDate = endYearMonth.atEndOfMonth();
                    endDate = java.sql.Date.valueOf(endLocalDate);

                    // 将结束时间设置为当天的最后一秒
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(endDate);
                    cal.set(Calendar.HOUR_OF_DAY, 23);
                    cal.set(Calendar.MINUTE, 59);
                    cal.set(Calendar.SECOND, 59);
                    endDate = cal.getTime();
                } else if (rangeType == TimeRangeType.DAILY) {
                    // 日度格式: YYYY-MM-DD
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    startDate = sdf.parse(startTime);
                    endDate = sdf.parse(endTime);

                    // 将结束时间设置为当天的最后一秒
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(endDate);
                    cal.set(Calendar.HOUR_OF_DAY, 23);
                    cal.set(Calendar.MINUTE, 59);
                    cal.set(Calendar.SECOND, 59);
                    endDate = cal.getTime();
                }
            } catch (ParseException e) {
                throw new IllegalArgumentException("时间格式错误，请使用 yyyy-MM 或 yyyy-MM-dd 格式");
            }
        }

        // 2. 执行SQL查询
        List<Map<String, Object>> rawData = workOrderMapper.selectStatsByRepairPerson(startDate, endDate);

        // 3. 处理查询结果
        for (Map<String, Object> row : rawData) {
            InspectionRepairWorkOrder dto = new InspectionRepairWorkOrder();

            // 设置基本字段
            dto.setRepairById((String) row.get("repair_by_id"));
            dto.setRepairBy((String) row.get("repair_by"));
            dto.setRepairDept((String) row.get("repair_dept"));

            // 设置统计字段
            Long totalCount = row.get("total_count") != null ? ((Number) row.get("total_count")).longValue() : 0L;
            Long completedCount = row.get("completed_count") != null ? ((Number) row.get("completed_count")).longValue() : 0L;
            Long uncompletedCount = row.get("uncompleted_count") != null ? ((Number) row.get("uncompleted_count")).longValue() : 0L;
            Long timeoutCount = row.get("timeout_count") != null ? ((Number) row.get("timeout_count")).longValue() : 0L;
            Double totalRepairHours = row.get("total_repair_hours") != null ? ((Number) row.get("total_repair_hours")).doubleValue() : 0.0;

            dto.setCompletedCount(completedCount.intValue());
            dto.setUncompletedCount(uncompletedCount.intValue());
            dto.setTimeoutCount(timeoutCount.intValue());
            dto.setTotalRepairHours(BigDecimal.valueOf(totalRepairHours).setScale(2, RoundingMode.HALF_UP));

            // 计算平均维修时长
            BigDecimal avgRepairHours = BigDecimal.ZERO;
            if (completedCount > 0) {
                avgRepairHours = BigDecimal.valueOf(totalRepairHours / completedCount)
                        .setScale(2, RoundingMode.HALF_UP);
            }
            dto.setAvgRepairHours(avgRepairHours);

            // 计算完成率
            String completionRate = "0.00";
            if (totalCount > 0) {
                BigDecimal rate = BigDecimal.valueOf(completedCount * 100.0 / totalCount)
                        .setScale(2, RoundingMode.HALF_UP);
                completionRate = rate + "";
            }
            dto.setCompletionRate(completionRate);

            result.add(dto);
        }

        return result;
    }

}
