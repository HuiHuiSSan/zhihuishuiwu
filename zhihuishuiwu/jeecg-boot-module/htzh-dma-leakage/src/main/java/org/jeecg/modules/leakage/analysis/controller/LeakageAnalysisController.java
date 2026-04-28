package org.jeecg.modules.leakage.analysis.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.formula.functions.T;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.leakage.analysis.entity.*;
import org.jeecg.modules.leakage.dmaproject.entity.LeakageDmaProject;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.text.SimpleDateFormat;
import org.jeecg.modules.leakage.analysis.entity.TotalScoreDtoInput;
import org.jeecg.modules.leakage.analysis.entity.TotalScoreDtoOutput;
import org.jeecg.modules.leakage.analysis.entity.GovratingDtoInput;
import org.jeecg.modules.leakage.analysis.entity.GovratingDtoOutput;
import org.springframework.web.servlet.ModelAndView;

/**
 * @Author: chenqp
 * @Description
 * @Date: Created in 15:18 2025/7/15
 * @Modifeied By:
 */

@Tag(name="漏损分析")
@RestController
@RequestMapping("/analysis/leakageAnalysis")
@Slf4j
public class LeakageAnalysisController  {




    @Operation(summary="最小流量报表")
    @GetMapping(value = "/minFlow")
    public Result<IPage<MinFlowDtoOutput>> minFlow(MinFlowDtoInput minFlowDtoInput,
                                                   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                                   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
        // 构造近7天日期的随机数据
        java.time.LocalDate today = java.time.LocalDate.now();
        
        // 构造分页对象
        Page<MinFlowDtoOutput> page = new Page<>(pageNo, pageSize);
        
        // 生成50条模拟数据
        String[] dmaIds = {"DMA001", "DMA002", "DMA003", "DMA004", "DMA005"};
        String[] partitionNames = {"五峰山分区", "文昌街道分区", "归德街道分区", "马山镇分区", "崮云湖街道分区"};
        String[] deviceAddrs = {"济南市长清区五峰山街道", "济南市长清区文昌街道", "济南市长清区归德街道", "济南市长清区马山镇街道", "济南市长清区崮云湖街道"};
        String[] hourIntervals = {"00:00-06:00", "01:00-07:00", "02:00-08:00", "23:00-05:00", "00:30-06:30"};
        
        // 计算总数据量
        int totalCount = 50;
        
        // 计算当前页的数据范围
        int startIndex = (pageNo - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, totalCount);
        
        List<MinFlowDtoOutput> list = new ArrayList<>();
        for (int i = startIndex; i < endIndex; i++) {
            // 构造每条记录的日期数据
            java.util.LinkedHashMap<String, Object> minFlowList = new java.util.LinkedHashMap<>();
            for (int j = 6; j >= 0; j--) {
                java.time.LocalDate date = today.minusDays(j);
                String dateStr = date.toString();
                // 随机数字，每条记录略有不同
                int value = 1 + (int)(Math.random() * 7) + (i % 3);
                minFlowList.put(dateStr, String.valueOf(value));
            }
            
            // 创建模拟数据
            MinFlowDtoOutput output = new MinFlowDtoOutput();
            output.setDmaInfoId(dmaIds[i % 5] + "-" + (i / 5 + 1));
            output.setPartitionName(partitionNames[i % 5] + "-" + (i / 5 + 1));
            output.setDeviceAddr(deviceAddrs[i % 5]);
            output.setAvgFlow(java.math.BigDecimal.valueOf(15.0 + Math.random() * 15)); // 15-30之间的随机数
            output.setHourInterval(hourIntervals[i % 5]);
            output.setMinFlowList(minFlowList);
            
            list.add(output);
        }
        
        page.setRecords(list);
        page.setTotal(totalCount);
        return Result.OK(page);
    }

    @Operation(summary="最小流量统计")
    @PostMapping("/flowCount")
    public Result<IPage<FlowCountDtoOutput>> flowCount(@RequestBody FlowCountDtoInput input) {
        // 设置默认分页参数
        int pageNo = input.getPageNo() != null ? input.getPageNo() : 1;
        int pageSize = input.getPageSize() != null ? input.getPageSize() : 10;
        
        // 创建分页对象
        Page<FlowCountDtoOutput> page = new Page<>(pageNo, pageSize);
        
        // 生成模拟数据（总共50条）
        String[] dmaNames =  {"五峰山分区", "文昌街道分区", "归德街道分区", "马山镇分区", "崮云湖街道分区"};
        String[] organizations = {"济南水务公司", "金惠水务公司", "长清区水务公司", "济南城乡水务公司", "水务公司"};
        String[] surgeRanges = {"0-10%", "5-15%", "10-20%", "0-12%", "8-18%"};
        String[] evaluations = {"正常", "偏低", "异常", "正常", "偏高"};
        
        // 计算总数据量
        int totalCount = 50;
        
        // 计算当前页的数据范围
        int startIndex = (pageNo - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, totalCount);
        
        List<FlowCountDtoOutput> resultList = new ArrayList<>();
        for (int i = startIndex; i < endIndex; i++) {
            FlowCountDtoOutput output = new FlowCountDtoOutput();
            output.setDmaPartitionName(dmaNames[i % 5] + "-" + (i / 5 + 1));
            output.setBelongOrganization(organizations[i % 5]);
            output.setYellowWarningValue(new BigDecimal(String.format("%.2f", 15 + Math.random() * 10))); // 15-25
            output.setRedAlarmValue(new BigDecimal(String.format("%.2f", 25 + Math.random() * 10))); // 25-35
            output.setQueryTime(new Date());
            output.setSurgeSecurityRange(surgeRanges[i % 5]);
            output.setActualDurationMinutes((int)(30 + Math.random() * 120)); // 30-150分钟
            output.setMinFlowEvaluation(evaluations[i % 5]);
            
            resultList.add(output);
        }
        
        // 设置分页数据
        page.setRecords(resultList);
        page.setTotal(totalCount);
        
        return Result.OK(page);
    }

    @Operation(summary="最小流量统计导出")
    @GetMapping("/flowCount/export")
    public ModelAndView exportFlowCount(
            @RequestParam(required = false) String dmaInfoId,
            @RequestParam(required = false) String timeType,
            @RequestParam(required = false) String queryTime) {
        try {
            // 根据参数查询数据（这里使用模拟数据）
            List<FlowCountDtoOutput> exportList = new ArrayList<>();
            
            // 生成导出数据
            String[] dmaNames =  {"五峰山分区", "文昌街道分区", "归德街道分区", "马山镇分区", "崮云湖街道分区"};
            String[] organizations = {"济南水务公司", "金惠水务公司", "长清区水务公司", "济南城乡水务公司", "水务公司"};
            String[] surgeRanges = {"0-10%", "5-15%", "10-20%", "0-12%", "8-18%"};
            String[] evaluations = {"正常", "偏低", "异常", "正常", "偏高"};
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            for (int i = 0; i < 50; i++) {
                FlowCountDtoOutput output = new FlowCountDtoOutput();
                output.setDmaPartitionName(dmaNames[i % 5] + "-" + (i / 5 + 1));
                output.setBelongOrganization(organizations[i % 5]);
                output.setYellowWarningValue(new BigDecimal(String.format("%.2f", 15 + Math.random() * 10))); // 15-25
                output.setRedAlarmValue(new BigDecimal(String.format("%.2f", 25 + Math.random() * 10))); // 25-35
                output.setQueryTime(new Date());
                output.setSurgeSecurityRange(surgeRanges[i % 5]);
                output.setActualDurationMinutes((int)(30 + Math.random() * 120)); // 30-150分钟
                output.setMinFlowEvaluation(evaluations[i % 5]);
                exportList.add(output);
            }
            
            // 设置导出参数
            ExportParams exportParams = new ExportParams("最小流量统计", "最小流量统计");
            ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
            mv.addObject(NormalExcelConstants.DATA_LIST, exportList);
            mv.addObject(NormalExcelConstants.CLASS, FlowCountDtoOutput.class);
            mv.addObject(NormalExcelConstants.PARAMS, exportParams);
            mv.addObject(NormalExcelConstants.FILE_NAME, "最小流量统计_" + System.currentTimeMillis());
            
            return mv;
            
        } catch (Exception e) {
            log.error("导出最小流量统计失败", e);
            throw new RuntimeException("导出失败：" + e.getMessage());
        }
    }

    @Operation(summary="产销差报表")
    @PostMapping("/nrwReport")
    public Result<IPage<NrwReportDtoOutput>> nrwReport(@RequestBody NrwReportDtoInput input) {
        // 设置默认分页参数
        int pageNo = input.getPageNo() != null ? input.getPageNo() : 1;
        int pageSize = input.getPageSize() != null ? input.getPageSize() : 10;

        // 创建分页对象
        Page<NrwReportDtoOutput> page = new Page<>(pageNo, pageSize);

        // 生成模拟数据（总共50条）
        String[] dmaNames =  {"五峰山分区", "文昌街道分区", "归德街道分区", "马山镇分区", "崮云湖街道分区"};
        String[] organizations = {"济南水务公司", "金惠水务公司", "长清区水务公司", "济南城乡水务公司", "水务公司"};

        // 计算总数据量
        int totalCount = 50;

        // 计算当前页的数据范围
        int startIndex = (pageNo - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, totalCount);

        List<NrwReportDtoOutput> resultList = new ArrayList<>();
        for (int i = startIndex; i < endIndex; i++) {
            NrwReportDtoOutput output = new NrwReportDtoOutput();
            output.setBelongOrganization(organizations[i % 5]);
            output.setOperationTime(new Date());
            output.setDateTime(new Date());
            output.setPartitionName(dmaNames[i % 5] + "-" + (i / 5 + 1));
            output.setPartitionType("测试类型");
            output.setWaterSelling(new BigDecimal(String.format("%.2f", 15 + Math.random() * 10)));
            output.setWaterSupply(new BigDecimal(String.format("%.2f", 15 + Math.random() * 10)));



            resultList.add(output);
        }

        // 设置分页数据
        page.setRecords(resultList);
        page.setTotal(totalCount);

        return Result.OK(page);
    }

    @Operation(summary="产销差报表-总分差统计导出")
    @GetMapping("/nrwReport/export")
    public ModelAndView exportNrwReport(
            @RequestParam(required = false) String dmaInfoId,
            @RequestParam(required = false) String timeType,
            @RequestParam(required = false) String queryTime) {
        try {
            // 根据参数查询数据（这里使用模拟数据）
            List<NrwReportDtoOutput> exportList = new ArrayList<>();
            
            // 生成导出数据
            String[] dmaNames =  {"五峰山分区", "文昌街道分区", "归德街道分区", "马山镇分区", "崮云湖街道分区"};
            String[] organizations = {"济南水务公司", "金惠水务公司", "长清区水务公司", "济南城乡水务公司", "水务公司"};

            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            for (int i = 0; i < 50; i++) {
                NrwReportDtoOutput output = new NrwReportDtoOutput();
                output.setBelongOrganization(organizations[i % 5]);
                output.setOperationTime(new Date());
                output.setDateTime(new Date());
                output.setPartitionName(dmaNames[i % 5] + "-" + (i / 5 + 1));
                output.setPartitionType("测试类型");
                output.setWaterSelling(new BigDecimal(String.format("%.2f", 15 + Math.random() * 10)));
                output.setWaterSupply(new BigDecimal(String.format("%.2f", 15 + Math.random() * 10)));
                exportList.add(output);
            }
            
            // 设置导出参数
            ExportParams exportParams = new ExportParams("产销差报表-总分差统计", "产销差报表-总分差统计");
            ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
            mv.addObject(NormalExcelConstants.DATA_LIST, exportList);
            mv.addObject(NormalExcelConstants.CLASS, NrwReportDtoOutput.class);
            mv.addObject(NormalExcelConstants.PARAMS, exportParams);
            mv.addObject(NormalExcelConstants.FILE_NAME, "产销差报表-总分差统计_" + System.currentTimeMillis());
            
            return mv;
            
        } catch (Exception e) {
            log.error("导出产销差报表失败", e);
            throw new RuntimeException("导出失败：" + e.getMessage());
        }
    }


    @Operation(summary="总分量差报表")
    @PostMapping("/diffReport")
    public Result<IPage<TotalCompDtoOutPut>> diffReport(@RequestBody TotalCompDtoInput input) {
        // 设置默认分页参数
        int pageNo = input.getPageNo() != null ? input.getPageNo() : 1;
        int pageSize = input.getPageSize() != null ? input.getPageSize() : 20;

        // 创建分页对象
        Page<TotalCompDtoOutPut> page = new Page<>(pageNo, pageSize);

        // 生成模拟数据（总共50）
        String[] partitionTypes = {"1438", "1439", "1440", "1441", "1442"};
        String[] dmaNames =  {"五峰山分区", "文昌街道分区", "归德街道分区", "马山镇分区", "崮云湖街道分区"};
        String[] organizations = {"济南水务公司", "金惠水务公司", "长清区水务公司", "济南城乡水务公司", "水务公司"};

        // 计算总数据量
        int totalCount = 50;

        // 计算当前页的数据范围
        int startIndex = (pageNo - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, totalCount);

        List<TotalCompDtoOutPut> resultList = new ArrayList<>();
        for (int i = startIndex; i < endIndex; i++) {
            TotalCompDtoOutPut output = new TotalCompDtoOutPut();
            output.setId("DMA" + String.format("%03d", i + 1));
            output.setPartitionName(dmaNames[i % 5] + "-" + (i / 5 + 1));
            output.setPartitionType(partitionTypes[i % 5]);
            output.setOrgName(organizations[i %5]);

            // 生成近一个月的每日总分量差数据
            Map<String, BigDecimal> dailyDiffData = new HashMap<>();
            LocalDate startDate = LocalDate.now().minusDays(30);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            
            for (int j = 0; j < 30; j++) {
                LocalDate date = startDate.plusDays(j);
                String dateStr = date.format(formatter);
                
                // 根据筛选条件生成数据
                BigDecimal diffValue = BigDecimal.ZERO;
                if (input.getMinDiff() != null && input.getMaxDiff() != null) {
                    // 如果设置了区间筛选，生成符合条件的数据
                    double minVal = input.getMinDiff().doubleValue();
                    double maxVal = input.getMaxDiff().doubleValue();
                    if (minVal <= maxVal) {
                        diffValue = BigDecimal.valueOf(minVal + Math.random() * (maxVal - minVal));
                    }
                } else {
                    // 生成0-10之间的随机数据
                    diffValue = BigDecimal.valueOf(Math.random() * 10);
                }
                
                // 保留2位小数
                diffValue = diffValue.setScale(2, BigDecimal.ROUND_HALF_UP);
                dailyDiffData.put(dateStr, diffValue);
            }
            
            output.setDailyDiffData(dailyDiffData);
            resultList.add(output);
        }

        // 设置分页数据
        page.setRecords(resultList);
        page.setTotal(totalCount);

        return Result.OK(page);
    }

    @Operation(summary="总分差分布")
    @PostMapping("/scoreDist")
    public Result<IPage<TotalScoreDtoOutput>> scoreDist(@RequestBody TotalScoreDtoInput input) {
        int pageNo = input.getPageNo() != null ? input.getPageNo() : 1;
        int pageSize = input.getPageSize() != null ? input.getPageSize() : 10;
        Page<TotalScoreDtoOutput> page = new Page<>(pageNo, pageSize);

        // 生成模拟数据
        List<TotalScoreDtoOutput> resultList = new ArrayList<>();
        for (int i = 0; i < pageSize; i++) {
            TotalScoreDtoOutput row = new TotalScoreDtoOutput();
            row.setId("R" + (i + 1));
            row.setRegionName("区域" + (i + 1));
            
            // 总分差率<5%的统计
            row.setCountBelow5(2);
            row.setPercentBelow5("20%");
            row.setAvgTotalScoreRateBelow5(new java.math.BigDecimal("3.2"));
            row.setAvgDailySupplyBelow5(new java.math.BigDecimal("800"));
            row.setAvgDailySellBelow5(new java.math.BigDecimal("780"));
            row.setTotalSupplyBelow5(new java.math.BigDecimal("24000"));
            row.setTotalSellBelow5(new java.math.BigDecimal("23400"));
            
            // 5%≤总分差率<10%的统计
            row.setCount5to10(3);
            row.setPercent5to10("30%");
            row.setAvgTotalScoreRate5to10(new java.math.BigDecimal("7.5"));
            row.setAvgDailySupply5to10(new java.math.BigDecimal("1000"));
            row.setAvgDailySell5to10(new java.math.BigDecimal("925"));
            row.setTotalSupply5to10(new java.math.BigDecimal("30000"));
            row.setTotalSell5to10(new java.math.BigDecimal("27750"));
            
            // 10%≤总分差率<20%的统计
            row.setCount10to20(2);
            row.setPercent10to20("20%");
            row.setAvgTotalScoreRate10to20(new java.math.BigDecimal("15.3"));
            row.setAvgDailySupply10to20(new java.math.BigDecimal("1200"));
            row.setAvgDailySell10to20(new java.math.BigDecimal("1016"));
            row.setTotalSupply10to20(new java.math.BigDecimal("36000"));
            row.setTotalSell10to20(new java.math.BigDecimal("30480"));
            
            // 20%≤总分差率<50%的统计
            row.setCount20to50(2);
            row.setPercent20to50("20%");
            row.setAvgTotalScoreRate20to50(new java.math.BigDecimal("35.8"));
            row.setAvgDailySupply20to50(new java.math.BigDecimal("1500"));
            row.setAvgDailySell20to50(new java.math.BigDecimal("963"));
            row.setTotalSupply20to50(new java.math.BigDecimal("45000"));
            row.setTotalSell20to50(new java.math.BigDecimal("28890"));
            
            // 总分差率≥50%的统计
            row.setCountAbove50(1);
            row.setPercentAbove50("10%");
            row.setAvgTotalScoreRateAbove50(new java.math.BigDecimal("65.2"));
            row.setAvgDailySupplyAbove50(new java.math.BigDecimal("2000"));
            row.setAvgDailySellAbove50(new java.math.BigDecimal("696"));
            row.setTotalSupplyAbove50(new java.math.BigDecimal("60000"));
            row.setTotalSellAbove50(new java.math.BigDecimal("20880"));
            
            resultList.add(row);
        }
        page.setRecords(resultList);
        page.setTotal(50);
        return Result.OK(page);
    }

    @Operation(summary="漏损分析")
    @PostMapping("/leakageAnalyse")
    public Result<IPage<LeakageAnalyseDtoOutput>> leakageAnalyse(@RequestBody LeakageAnalyseDtoInput input) {
        // 设置默认分页参数
        int pageNo = input.getPageNo() != null ? input.getPageNo() : 1;
        int pageSize = input.getPageSize() != null ? input.getPageSize() : 10;

        // 创建分页对象
        Page<LeakageAnalyseDtoOutput> page = new Page<>(pageNo, pageSize);

        // 生成模拟数据（总共50条）
        String[] dmaNames =  {"五峰山分区", "文昌街道分区", "归德街道分区", "马山镇分区", "崮云湖街道分区"};
        String[] organizations = {"济南水务公司", "金惠水务公司", "长清区水务公司", "济南城乡水务公司", "水务公司"};

        // 计算总数据量
        int totalCount = 50;

        // 计算当前页的数据范围
        int startIndex = (pageNo - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, totalCount);

        List<LeakageAnalyseDtoOutput> resultList = new ArrayList<>();
        for (int i = startIndex; i < endIndex; i++) {
            LeakageAnalyseDtoOutput output = new LeakageAnalyseDtoOutput();
            output.setId("LA" + String.format("%03d", i + 1));
            output.setDmaPartitionName(dmaNames[i % 5] + "-" + (i / 5 + 1));
            output.setBelongOrganization(organizations[i % 5]);
            
            // 生成模拟数据
            BigDecimal waterSupply = new BigDecimal(String.format("%.2f", 1000 + Math.random() * 500));
            BigDecimal totalWaterConsumption = new BigDecimal(String.format("%.2f", 800 + Math.random() * 300));
            BigDecimal revenueWater = new BigDecimal(String.format("%.2f", 700 + Math.random() * 200));
            BigDecimal freeWater = new BigDecimal(String.format("%.2f", 50 + Math.random() * 100));
            BigDecimal totalLeakage = waterSupply.subtract(totalWaterConsumption);
            BigDecimal visibleHiddenLeakage = new BigDecimal(String.format("%.2f", totalLeakage.doubleValue() * 0.7));
            BigDecimal otherLeakage = totalLeakage.subtract(visibleHiddenLeakage);
            BigDecimal leakageRate = totalLeakage.divide(waterSupply, 4, BigDecimal.ROUND_HALF_UP).multiply(new BigDecimal("100"));
            
            output.setWaterSupply(waterSupply);
            output.setTotalWaterConsumption(totalWaterConsumption);
            output.setRevenueWater(revenueWater);
            output.setFreeWater(freeWater);
            output.setTotalLeakage(totalLeakage);
            output.setVisibleHiddenLeakage(visibleHiddenLeakage);
            output.setOtherLeakage(otherLeakage);
            output.setLeakageRate(leakageRate);
            output.setQueryTime(new Date());
            
            resultList.add(output);
        }

        // 设置分页数据
        page.setRecords(resultList);
        page.setTotal(totalCount);

        return Result.OK(page);
    }

    @Operation(summary="漏损分析导出")
    @GetMapping("/leakageAnalyse/export")
    public ModelAndView exportLeakageAnalyse(
            @RequestParam(required = false) String dmaInfoId,
            @RequestParam(required = false) String timeType,
            @RequestParam(required = false) String queryTime) {
        try {
            // 根据参数查询数据（这里使用模拟数据）
            List<LeakageAnalyseDtoOutput> exportList = new ArrayList<>();
            
            // 生成导出数据
            String[] dmaNames =  {"五峰山分区", "文昌街道分区", "归德街道分区", "马山镇分区", "崮云湖街道分区"};
            String[] organizations = {"济南水务公司", "金惠水务公司", "长清区水务公司", "济南城乡水务公司", "水务公司"};

            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            for (int i = 0; i < 50; i++) {
                LeakageAnalyseDtoOutput output = new LeakageAnalyseDtoOutput();
                output.setId("LA" + String.format("%03d", i + 1));
                output.setDmaPartitionName(dmaNames[i % 5] + "-" + (i / 5 + 1));
                output.setBelongOrganization(organizations[i % 5]);
                
                // 生成模拟数据
                BigDecimal waterSupply = new BigDecimal(String.format("%.2f", 1000 + Math.random() * 500));
                BigDecimal totalWaterConsumption = new BigDecimal(String.format("%.2f", 800 + Math.random() * 300));
                BigDecimal revenueWater = new BigDecimal(String.format("%.2f", 700 + Math.random() * 200));
                BigDecimal freeWater = new BigDecimal(String.format("%.2f", 50 + Math.random() * 100));
                BigDecimal totalLeakage = waterSupply.subtract(totalWaterConsumption);
                BigDecimal visibleHiddenLeakage = new BigDecimal(String.format("%.2f", totalLeakage.doubleValue() * 0.7));
                BigDecimal otherLeakage = totalLeakage.subtract(visibleHiddenLeakage);
                BigDecimal leakageRate = totalLeakage.divide(waterSupply, 4, BigDecimal.ROUND_HALF_UP).multiply(new BigDecimal("100"));
                
                output.setWaterSupply(waterSupply);
                output.setTotalWaterConsumption(totalWaterConsumption);
                output.setRevenueWater(revenueWater);
                output.setFreeWater(freeWater);
                output.setTotalLeakage(totalLeakage);
                output.setVisibleHiddenLeakage(visibleHiddenLeakage);
                output.setOtherLeakage(otherLeakage);
                output.setLeakageRate(leakageRate);
                output.setQueryTime(new Date());
                
                exportList.add(output);
            }
            
            // 设置导出参数
            ExportParams exportParams = new ExportParams("漏损分析", "漏损分析");
            ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
            mv.addObject(NormalExcelConstants.DATA_LIST, exportList);
            mv.addObject(NormalExcelConstants.CLASS, LeakageAnalyseDtoOutput.class);
            mv.addObject(NormalExcelConstants.PARAMS, exportParams);
            mv.addObject(NormalExcelConstants.FILE_NAME, "漏损分析_" + System.currentTimeMillis());
            
            return mv;
            
        } catch (Exception e) {
            log.error("导出漏损分析失败", e);
            throw new RuntimeException("导出失败：" + e.getMessage());
        }
    }

    @Operation(summary="漏损治理评价")
    @PostMapping("/govrating")
    public Result<IPage<GovratingDtoOutput>> govrating(@RequestBody GovratingDtoInput input) {
        // 设置默认分页参数
        int pageNo = input.getPageNo() != null ? input.getPageNo() : 1;
        int pageSize = input.getPageSize() != null ? input.getPageSize() : 10;

        // 创建分页对象
        Page<GovratingDtoOutput> page = new Page<>(pageNo, pageSize);

        // 生成模拟数据（总共50条）
        String[] riskSources = {"最小流量异常", "压力异常", "流量突变", "设备故障", "管网破损"};
        String[] assessmentForms = {"考核表A", "考核表B", "考核表C", "考核表D", "考核表E"};
        String[] gisNumbers = {"GIS001", "GIS002", "GIS003", "GIS004", "GIS005"};
        String[] leakageSituations = {"轻微漏损", "中度漏损", "严重漏损", "紧急漏损", "测试漏损"};
        String[] leakageReasons = {"管道老化", "施工损坏", "压力过高", "材料缺陷", "维护不当"};
        String[] treatmentResults = {"优秀", "良好", "一般", "较差", "待改进"};
        String[] suggestedMeasures = {"更换管道", "降低压力", "加强维护", "定期检查", "立即修复"};
        String[] verifiers = {"系统管理员", "技术员李珑", "技术员梁思成", "维护员于林", "维护员曾志豪"};
        String[] dmaNames =  {"五峰山分区", "文昌街道分区", "归德街道分区", "马山镇分区", "崮云湖街道分区"};

        // 计算总数据量
        int totalCount = 50;

        // 计算当前页的数据范围
        int startIndex = (pageNo - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, totalCount);

        List<GovratingDtoOutput> resultList = new ArrayList<>();
        for (int i = startIndex; i < endIndex; i++) {
            GovratingDtoOutput output = new GovratingDtoOutput();
            output.setId("GR" + String.format("%03d", i + 1));
            output.setLeakageNumber("DMAL." + (51748919681L + i));
            output.setRiskSource(riskSources[i % 5]);
            output.setAssessmentForm(assessmentForms[i % 5]);
            output.setGisNumber(gisNumbers[i % 5] + "-" + (i / 5 + 1));
            output.setLeakageSituation(leakageSituations[i % 5] + (i % 3 == 0 ? String.valueOf(i + 1) : ""));
            output.setLeakageReason(leakageReasons[i % 5]);
            output.setBeforeTreatmentMinFlow(new BigDecimal(String.format("%.2f", 10 + Math.random() * 20)));
            output.setAfterTreatmentMinFlow(new BigDecimal(String.format("%.2f", 5 + Math.random() * 10)));
            output.setTreatmentResult(treatmentResults[i % 5]);
            output.setSuggestedMeasures(suggestedMeasures[i % 5] + (i % 2 == 0 ? String.valueOf(i + 1) : ""));
            output.setVerificationTime(LocalDateTime.now().minusDays(i % 30));
            output.setVerifier(verifiers[i % 5]);
            output.setDmaPartitionName(dmaNames[i % 5] + "-" + (i / 5 + 1));
            output.setCreateTime(LocalDateTime.now().minusDays(i % 30));
            output.setUpdateTime(LocalDateTime.now().minusDays(i % 30));

            resultList.add(output);
        }

        // 设置分页数据
        page.setRecords(resultList);
        page.setTotal(totalCount);

        return Result.OK(page);
    }
    @Operation(summary = "分区GIS及报警情况")
    @PostMapping("/dmaSituation")
    public Result<DmaSituationDtoOutput> dmaSituation(@RequestBody DmaSituationDtoInput input) {
        DmaSituationDtoOutput output = new DmaSituationDtoOutput();
        output.setDmaInfoId(input.getDmaInfoId());
        output.setDmaName("五峰山分区");
        output.setGeoJson("{\"type\":\"Polygon\",\"coordinates\":[[[117.1,36.6],[117.2,36.6],[117.2,36.7],[117.1,36.7],[117.1,36.6]]]}");

        // 报警等级统计
        List<DmaSituationDtoOutput.AlarmLevelCount> alarmLevelList = new ArrayList<>();
        alarmLevelList.add(new DmaSituationDtoOutput.AlarmLevelCount() {{ setLevel("高"); setCount(2); }});
        alarmLevelList.add(new DmaSituationDtoOutput.AlarmLevelCount() {{ setLevel("中"); setCount(5); }});
        alarmLevelList.add(new DmaSituationDtoOutput.AlarmLevelCount() {{ setLevel("低"); setCount(8); }});
        output.setAlarmLevelList(alarmLevelList);

        // 设备报警列表
        List<DmaSituationDtoOutput.DeviceAlarm> deviceAlarmList = new ArrayList<>();
        deviceAlarmList.add(new DmaSituationDtoOutput.DeviceAlarm() {{ setDeviceAddr("设备A"); setAlarmContent("压力异常"); }});
        deviceAlarmList.add(new DmaSituationDtoOutput.DeviceAlarm() {{ setDeviceAddr("设备B"); setAlarmContent("流量突变"); }});
        output.setDeviceAlarmList(deviceAlarmList);

        // 漏损情况
        output.setTotalWaterConsumption(new BigDecimal("12345.68"));
        output.setTotalWaterSupply(new BigDecimal("12345.67"));
        output.setTotalWaterSell(new BigDecimal("11234.56"));
        output.setLeakageWater(new BigDecimal("1234.56"));
        output.setLeakageRate(new BigDecimal("8.99"));
        output.setDiffValue(new BigDecimal("1111.11"));
        output.setDiffRate(new BigDecimal("9.01"));

        // 夜间最小流量趋势
        List<DmaSituationDtoOutput.NightMinFlowTrend> trendList = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            DmaSituationDtoOutput.NightMinFlowTrend trend = new DmaSituationDtoOutput.NightMinFlowTrend();
            trend.setDate("2024-04-" + (20 + i));
            trend.setMinFlow(new BigDecimal(100 + i * 5));
            trendList.add(trend);
        }
        output.setNightMinFlowTrendList(trendList);

        return Result.OK(output);
    }


    @Operation(summary = "压力突降分析")
    @PostMapping("/suddenDropAnalysis")
    public Result<IPage<SuddenDropDtoOutput>> suddenDropAnalysis(@RequestBody SuddenDropDtoInput input) {
        int pageNo = input.getPageNo() != null ? input.getPageNo() : 1;
        int pageSize = input.getPageSize() != null ? input.getPageSize() : 10;
        Page<SuddenDropDtoOutput> page = new Page<>(pageNo, pageSize);

        // 模拟数据
        List<SuddenDropDtoOutput> resultList = new ArrayList<>();
        for (int i = 0; i < pageSize; i++) {
            SuddenDropDtoOutput row = new SuddenDropDtoOutput();
            row.setIndex((pageNo - 1) * pageSize + i + 1);
            row.setDropTime("2024-04-2" + (i + 1) + " 08:0" + i);
            row.setDeviceAddr("DEV20240" + i);
            row.setDmaName("DMA分区" + ((i % 3) + 1));
            row.setGisNumber("GIS00" + i);
            row.setAvg7Days(new BigDecimal("0.32" + i));
            row.setBeforeDrop(new BigDecimal("0.40" + i));
            row.setAfterDrop(new BigDecimal("0.20" + i));
            row.setAlarmLevel(i % 3 == 0 ? "高" : (i % 3 == 1 ? "中" : "低"));
            resultList.add(row);
        }
        page.setRecords(resultList);
        page.setTotal(50);
        return Result.OK(page);
    }


    @Operation(summary = "瞬时流量突增分析")
    @PostMapping("/suddenSurgeAnalysis")
    public Result<IPage<SuddenSurgeDtoOutput>> suddenSurgeAnalysis(@RequestBody SuddenSurgeDtoInput input) {
        int pageNo = input.getPageNo() != null ? input.getPageNo() : 1;
        int pageSize = input.getPageSize() != null ? input.getPageSize() : 10;
        Page<SuddenSurgeDtoOutput> page = new Page<>(pageNo, pageSize);

        // 模拟数据
        List<SuddenSurgeDtoOutput> resultList = new ArrayList<>();
        for (int i = 0; i < pageSize; i++) {
            SuddenSurgeDtoOutput row = new SuddenSurgeDtoOutput();
            row.setIndex((pageNo - 1) * pageSize + i + 1);
            row.setSurgeTime("2024-04-2" + (i + 1) + " 09:0" + i);
            row.setDeviceAddr("DEV20240" + i);
            row.setDmaName("DMA分区" + ((i % 3) + 1));
            row.setGisNumber("GIS00" + i);
            row.setAvg7Days(new BigDecimal("12.3" + i));
            row.setAlarmLevel(i % 3 == 0 ? "高" : (i % 3 == 1 ? "中" : "低"));
            resultList.add(row);
        }
        page.setRecords(resultList);
        page.setTotal(50);
        return Result.OK(page);
    }
    @Operation(summary = "设备压力数据")
    @PostMapping("/devicePressureData")
    public Result<List<Map<String, Object>>> devicePressureData(@RequestBody DevicePressureDtoInput input) {
        // 这里返回模拟数据，实际开发请替换为真实业务逻辑
        List<Map<String, Object>> result = new ArrayList<>();
        // 假设查询7天
        for (int i = 0; i < 7; i++) {
            Map<String, Object> map = new HashMap<>();
            String date = "2025-07-0" + (i + 1);
            String value = String.format("%.2f", 1.0 + i * 0.1); // 模拟压力值
            map.put(date, value);
            result.add(map);
        }
        return Result.OK(result);
    }

    @Operation(summary = "管网压力监测分析数据")
    @PostMapping("/pipePressureAnalysis")
    public Result<List<PipePressureDtoOutput>> pipePressureAnalysis(@RequestBody PipePressureDtoInput input) {
        // 这里返回模拟数据，实际开发请替换为真实业务逻辑
        List<PipePressureDtoOutput> result = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            PipePressureDtoOutput dto = new PipePressureDtoOutput();
            dto.setDeviceId("DEV20240" + i);
            dto.setDeviceAddr("设备地址" + (i + 1));
            dto.setDevicePressure(String.format("%.2f", 1.0 + i * 0.2));
            result.add(dto);
        }
        return Result.OK(result);
    }

    // ==================== DMA分区漏损情况相关接口 ====================

    @Operation(summary = "获取报警数据")
    @PostMapping("/alarmData")
    public Result<Map<String, Object>> getAlarmData(@RequestBody Map<String, Object> params) {
        String dmaInfoId = (String) params.get("dmaInfoId");
        String timeType = (String) params.get("timeType");
        String date = (String) params.get("date");
        
        log.info("获取报警数据 - dmaInfoId: {}, timeType: {}, date: {}", dmaInfoId, timeType, date);
        
        Map<String, Object> result = new HashMap<>();
        
        // 根据dmaInfoId查询报警数据
        // 这里应该根据实际的dmaInfoId查询数据库
        // 目前返回模拟数据
        result.put("redCount", 2);
        result.put("orangeCount", 5);
        
        // 报警列表
        List<Map<String, Object>> alarmList = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Map<String, Object> alarm = new HashMap<>();
            alarm.put("id", "ALM" + String.format("%03d", i + 1));
            alarm.put("alarmTime", "2025-01-22 08:3" + i + ":00");
            alarm.put("alarmContent", "压力异常报警-" + (i + 1));
            alarm.put("alarmLevel", i % 3 == 0 ? "red" : (i % 3 == 1 ? "orange" : "yellow"));
            alarm.put("deviceAddr", "设备地址" + (i + 1));
            alarm.put("dmaInfoId", dmaInfoId);
            alarmList.add(alarm);
        }
        result.put("alarmList", alarmList);
        
        return Result.OK(result);
    }

    @Operation(summary = "获取漏损数据")
    @PostMapping("/leakageData")
    public Result<Map<String, Object>> getLeakageData(@RequestBody Map<String, Object> params) {
        String dmaInfoId = (String) params.get("dmaInfoId");
        String timeType = (String) params.get("timeType");
        String date = (String) params.get("date");
        
        log.info("获取漏损数据 - dmaInfoId: {}, timeType: {}, date: {}", dmaInfoId, timeType, date);
        
        Map<String, Object> result = new HashMap<>();
        
        // 根据dmaInfoId查询漏损数据
        // 这里应该根据实际的dmaInfoId查询数据库
        // 目前返回模拟数据
        result.put("supplyVolume", 1250.5);        // 供水水量
        result.put("totalConsumption", 1180.2);    // 总用水量
        result.put("totalSales", 1100.8);          // 总售水量
        result.put("leakageVolume", 70.3);         // 漏损水量
        result.put("leakageRate", 5.6);            // 漏损率
        result.put("productionSalesDiff", 149.7);  // 产销差量
        result.put("productionSalesRate", 12.0);   // 产销差率
        result.put("dmaInfoId", dmaInfoId);
        
        return Result.OK(result);
    }

    @Operation(summary = "获取夜间流量数据")
    @PostMapping("/nightFlowData")
    public Result<List<Map<String, Object>>> getNightFlowData(@RequestBody Map<String, Object> params) {
        String dmaInfoId = (String) params.get("dmaInfoId");
        String timeType = (String) params.get("timeType");
        String date = (String) params.get("date");
        
        log.info("获取夜间流量数据 - dmaInfoId: {}, timeType: {}, date: {}", dmaInfoId, timeType, date);
        
        List<Map<String, Object>> result = new ArrayList<>();
        
        // 根据dmaInfoId查询夜间流量数据
        // 这里应该根据实际的dmaInfoId查询数据库
        // 目前返回模拟数据（6小时）
        for (int i = 0; i < 6; i++) {
            Map<String, Object> flow = new HashMap<>();
            flow.put("time", String.format("%02d:00:00", i));
            flow.put("flowRate", 400 + Math.random() * 400); // 400-800之间的随机值
            flow.put("dmaInfoId", dmaInfoId);
            result.add(flow);
        }
        
        return Result.OK(result);
    }

    @Operation(summary = "获取设备列表")
    @PostMapping("/deviceList")
    public Result<List<Map<String, Object>>> getDeviceList(@RequestBody Map<String, Object> params) {
        String dmaInfoId = (String) params.get("dmaInfoId");
        String timeType = (String) params.get("timeType");
        String date = (String) params.get("date");
        
        log.info("获取设备列表 - dmaInfoId: {}, timeType: {}, date: {}", dmaInfoId, timeType, date);
        
        List<Map<String, Object>> result = new ArrayList<>();
        
        // 根据dmaInfoId查询设备列表数据
        // 这里应该根据实际的dmaInfoId查询数据库
        // 目前返回模拟数据
        for (int i = 0; i < 10; i++) {
            Map<String, Object> device = new HashMap<>();
            device.put("id", "DEV" + String.format("%03d", i + 1));
            device.put("deviceAddr", "设备地址" + (i + 1));
            device.put("deviceType", i % 3 == 0 ? "压力传感器" : (i % 3 == 1 ? "流量计" : "阀门"));
            device.put("status", i % 2 == 0 ? "正常" : "异常");
            device.put("dmaInfoId", dmaInfoId);
            result.add(device);
        }
        
        return Result.OK(result);
    }
}
