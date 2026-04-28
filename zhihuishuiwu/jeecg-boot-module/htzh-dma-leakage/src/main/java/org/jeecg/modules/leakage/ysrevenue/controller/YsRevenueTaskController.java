package org.jeecg.modules.leakage.ysrevenue.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.leakage.ysrevenue.task.YsRevenueScheduledTask;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 亿水营收系统定时任务控制器
 * @Author: chenqp
 * @Description: 提供手动触发数据刷新的接口
 * @Date: Created in 2025/8/7
 */
@Slf4j
@RestController
@RequestMapping("/revenue/task")
public class YsRevenueTaskController {

    @Autowired
    private YsRevenueScheduledTask ysRevenueScheduledTask;

    /**
     * 手动触发数据刷新
     * 用于测试或紧急刷新所有营收数据缓存
     */
    @Operation(summary = "手动触发数据刷新")
    @PostMapping("/manualRefresh")
    public Result<String> manualRefresh() {
        try {
            log.info("收到手动刷新请求，开始执行数据刷新...");
            ysRevenueScheduledTask.manualRefresh();
            return Result.ok("数据刷新任务已启动，请查看日志了解执行情况");
        } catch (Exception e) {
            log.error("手动刷新失败: {}", e.getMessage(), e);
            return Result.error("手动刷新失败: " + e.getMessage());
        }
    }

    /**
     * 仅清理缓存
     * 用于测试或紧急清理所有营收数据缓存
     */
    @Operation(summary = "仅清理缓存")
    @PostMapping("/clearCache")
    public Result<String> clearCache() {
        try {
            log.info("收到清理缓存请求，开始清理ys_revenue:相关缓存...");
            ysRevenueScheduledTask.clearCacheOnly();
            return Result.ok("缓存清理任务已启动，请查看日志了解执行情况");
        } catch (Exception e) {
            log.error("清理缓存失败: {}", e.getMessage(), e);
            return Result.error("清理缓存失败: " + e.getMessage());
        }
    }
} 