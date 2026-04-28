package org.jeecg.modules.manage.bigScreen.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.manage.bigScreen.entity.PipeNetworkAssetStatistics;
import org.jeecg.modules.manage.bigScreen.service.IPipeNetworkAssetStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description: 管网资产及部件统计Controller
 * @Author: jeecg-boot
 * @Date: 2025-01-27
 * @Version: V1.0
 */
@Slf4j
@RestController
@RequestMapping("/bigScreen/pipeNetworkAsset")
@Tag(name = "管网资产及部件统计", description = "管网资产及部件统计相关接口")
public class PipeNetworkAssetStatisticsController {

    @Autowired
    private IPipeNetworkAssetStatisticsService pipeNetworkAssetStatisticsService;

    /**
     * 获取管网资产及部件统计数据
     * @param year 年份（可选，格式：yyyy，例如：2025）
     * @return 管网资产及部件统计结果
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取管网资产及部件统计数据", description = "获取管网总长度和按资产类型分类的统计信息，支持按创建年份筛选")
    public Result<PipeNetworkAssetStatistics> getPipeNetworkAssetStatistics(
            @RequestParam(required = false) Integer year) {
        log.info("开始获取管网资产及部件统计数据，年份：{}", year);
        
        try {
            PipeNetworkAssetStatistics statistics = pipeNetworkAssetStatisticsService.getPipeNetworkAssetStatistics(year);
            return Result.OK(statistics);
        } catch (Exception e) {
            log.error("获取管网资产及部件统计数据失败", e);
            return Result.error("获取管网资产及部件统计数据失败：" + e.getMessage());
        }
    }
}
