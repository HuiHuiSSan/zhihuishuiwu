package org.jeecg.modules.leakage.ysrevenue.task;

import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.leakage.ysrevenue.controller.YsRevenueController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 亿水营收系统数据定时刷新任务
 * @Author: chenqp
 * @Description: 每天凌晨2点自动刷新所有营收数据缓存
 * @Date: Created in 2025/8/7
 */
@Slf4j
@Component
public class YsRevenueScheduledTask {

    @Autowired
    private YsRevenueController ysRevenueController;

    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * 每天凌晨2点执行数据刷新任务
     * cron表达式：秒 分 时 日 月 周
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void refreshRevenueData() {
        log.info("开始执行亿水营收系统数据定时刷新任务...");
        
        try {
            // 0. 先删除所有ys_revenue:开头的缓存
            log.info("开始清理ys_revenue:相关缓存...");
            deleteRevenueCache();
            log.info("ys_revenue:相关缓存清理完成");

            // 1. 刷新监管驾驶舱-全年用水数据
            // 1. 刷新监管驾驶舱-全年用水数据
            log.info("刷新监管驾驶舱-全年用水数据...");
            ysRevenueController.selectUseWaterAllYear();
            log.info("监管驾驶舱-全年用水数据刷新完成");




            // 2. 刷新运管驾驶舱-一张图-供水水量情况
            log.info("刷新运管驾驶舱-一张图-供水水量情况...");
            ysRevenueController.selectProvideWater();
            log.info("运管驾驶舱-一张图-供水水量情况刷新完成");

            // 3. 刷新运管驾驶舱-一张图-用水性质分类（1-12月）
            log.info("刷新运管驾驶舱-一张图-用水性质分类数据...");
            for (int month = 1; month <= 12; month++) {
                try {
                    ysRevenueController.selectUseWaterType(month);
                    log.info("用水性质分类数据 - {}月 刷新完成", month);
                } catch (Exception e) {
                    log.error("用水性质分类数据 - {}月 刷新失败: {}", month, e.getMessage());
                }
            }

            // 4. 刷新运管驾驶舱-营收专题-售水数据
            log.info("刷新运管驾驶舱-营收专题-售水数据...");
            ysRevenueController.selectUseWaterTypeYoY();
            log.info("运管驾驶舱-营收专题-售水数据刷新完成");

            // 5. 刷新运管驾驶舱-营收专题-水量构成
            log.info("刷新运管驾驶舱-营收专题-水量构成...");
            ysRevenueController.selectWaterComposition();
            log.info("运管驾驶舱-营收专题-水量构成刷新完成");

            // 6. 刷新运管驾驶舱-营收专题-收费统计
            log.info("刷新运管驾驶舱-营收专题-收费统计...");
            ysRevenueController.selectChargeStatistics();
            log.info("运管驾驶舱-营收专题-收费统计刷新完成");

            // 7. 刷新运管驾驶舱-营收专题-水费回收率
            log.info("刷新运管驾驶舱-营收专题-水费回收率...");
            ysRevenueController.selectWaterFeeRecoveryRate();
            log.info("运管驾驶舱-营收专题-水费回收率刷新完成");

            // 8. 刷新运管驾驶舱-营收专题-水量趋势（居民2.9元）
            log.info("刷新运管驾驶舱-营收专题-水量趋势（居民2.9元）...");
            ysRevenueController.selectWaterTrend();
            log.info("运管驾驶舱-营收专题-水量趋势（居民2.9元）刷新完成");

            // 9. 刷新运管驾驶舱-营收专题-报警数据统计
            log.info("刷新运管驾驶舱-营收专题-报警数据统计...");
            ysRevenueController.selectAlarmStatistics();
            log.info("运管驾驶舱-营收专题-报警数据统计刷新完成");





            log.info("亿水营收系统数据定时刷新任务执行完成！");

        } catch (Exception e) {
            log.error("亿水营收系统数据定时刷新任务执行失败: {}", e.getMessage(), e);
        }
    }


    @Scheduled(cron = "0 30 2 * * ?")
    public void refreshWellVillageStatistics(){

        try {
        log.info("刷新GIS一张图-农村表井数据统计...");
        ysRevenueController.selectWellVillageStatistics();
        log.info("GIS一张图-农村表井数据统计刷新完成");
    } catch (Exception e) {
        log.error("亿水营收系统数据定时刷新任务执行失败: {}", e.getMessage(), e);
    }
    }
    @Scheduled(cron = "0 0 3 * * ?")
    public void refreshProjectUserData(){

        try {
        // 8. 刷新所有项目的用户数据（根据projectId和adCode）
        log.info("刷新所有项目的用户数据...");
        cacheAllProjectUserData();
        log.info("所有项目的用户数据刷新完成");
        } catch (Exception e) {
            log.error("亿水营收系统数据定时刷新任务执行失败: {}", e.getMessage(), e);
        }
    }
    /**
     * 删除所有ys_revenue:开头的缓存
     */
    private void deleteRevenueCache() {
        try {
            // 使用keys命令查找所有以ys_revenue:开头的key
            Set<String> keys = redisTemplate.keys("ys_revenue:*");
            if (keys != null && !keys.isEmpty()) {
                log.info("找到{}个ys_revenue:相关缓存key，开始删除...", keys.size());
                redisTemplate.delete(keys);
                log.info("成功删除{}个ys_revenue:相关缓存", keys.size());
            } else {
                log.info("未找到ys_revenue:相关缓存");
            }
        } catch (Exception e) {
            log.error("删除ys_revenue:缓存失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 手动触发数据刷新（用于测试或紧急刷新）
     */
    public void manualRefresh() {
        log.info("手动触发亿水营收系统数据刷新...");
        refreshRevenueData();
        refreshWellVillageStatistics();
        refreshProjectUserData();
    }

    /**
     * 仅清理缓存（用于测试）
     */
    public void clearCacheOnly() {
        log.info("手动清理ys_revenue:相关缓存...");
        deleteRevenueCache();
        log.info("手动清理缓存完成");
    }

    /**
     * 缓存所有项目的用户数据
     * 从 ys_revenue:well_village 缓存中获取所有项目的 projectId 和 adCode
     * 然后调用 selectWellVillageUsers 接口缓存每个项目的用户数据
     */
    private void cacheAllProjectUserData() {
        try {
            String wellVillageCacheKey = "ys_revenue:well_village";
            
            // 检查缓存是否存在
            if (!redisTemplate.hasKey(wellVillageCacheKey)) {
                log.warn("未找到 {} 缓存，无法获取项目列表", wellVillageCacheKey);
                return;
            }
            
            // 获取所有项目数据
            Map<Object, Object> allProjects = redisTemplate.opsForHash().entries(wellVillageCacheKey);
            
            if (allProjects == null || allProjects.isEmpty()) {
                log.warn("项目列表为空，跳过用户数据缓存");
                return;
            }
            
            log.info("找到 {} 个项目，开始缓存用户数据...", allProjects.size());
            
            int successCount = 0;
            int failCount = 0;
            
            // 遍历所有项目
            for (Map.Entry<Object, Object> entry : allProjects.entrySet()) {
                try {
                    Map<String, Object> projectData = (Map<String, Object>) entry.getValue();
                    Integer projectId = (Integer) projectData.get("id");
                    String adCode = (String) projectData.get("region");
                    
                    if (projectId == null || adCode == null || adCode.isEmpty()) {
                        log.warn("项目数据不完整，跳过：projectId={}, adCode={}", projectId, adCode);
                        failCount++;
                        continue;
                    }
                    
                    // 调用 controller 方法缓存用户数据
                    log.debug("缓存项目 {} (adCode: {}) 的用户数据", projectId, adCode);
                    ysRevenueController.selectWellVillageUsers(projectId, adCode);
                    successCount++;
                    
                    // 避免请求过快，休眠100ms
                    Thread.sleep(100);
                    
                } catch (Exception e) {
                    log.error("缓存项目用户数据失败：{}", e.getMessage());
                    failCount++;
                }
            }
            
            log.info("项目用户数据缓存完成，成功: {}, 失败: {}", successCount, failCount);
            
        } catch (Exception e) {
            log.error("缓存所有项目用户数据失败: {}", e.getMessage(), e);
        }
    }
} 