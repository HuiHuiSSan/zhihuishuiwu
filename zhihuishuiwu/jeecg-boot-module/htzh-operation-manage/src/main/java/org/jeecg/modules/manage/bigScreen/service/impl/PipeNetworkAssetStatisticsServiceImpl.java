package org.jeecg.modules.manage.bigScreen.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.manage.bigScreen.entity.PipeNetworkAssetStatistics;
import org.jeecg.modules.manage.bigScreen.mapper.PipeNetworkAssetStatisticsMapper;
import org.jeecg.modules.manage.bigScreen.service.IPipeNetworkAssetStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * @Description: 管网资产及部件统计Service实现类
 * @Author: jeecg-boot
 * @Date: 2025-01-27
 * @Version: V1.0
 */
@Slf4j
@Service
public class PipeNetworkAssetStatisticsServiceImpl implements IPipeNetworkAssetStatisticsService {

    @Autowired
    private PipeNetworkAssetStatisticsMapper pipeNetworkAssetStatisticsMapper;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public PipeNetworkAssetStatistics getPipeNetworkAssetStatistics(Integer year) {
        log.info("开始获取管网资产及部件统计数据，年份：{}", year);
        
        try {
            // 获取管网总长度统计
            PipeNetworkAssetStatistics.AssetStatistics totalPipelineLength = 
                pipeNetworkAssetStatisticsMapper.getTotalPipelineLength(year);
            if (totalPipelineLength == null) {
                totalPipelineLength = new PipeNetworkAssetStatistics.AssetStatistics()
                    .setAssetName("管网总长度")
                    .setAssetCount(BigDecimal.ZERO)
                    .setUnit("KM");
            }
            
            // 获取资产类型统计
            List<PipeNetworkAssetStatistics.AssetStatistics> assetTypeStatisticsList = 
                pipeNetworkAssetStatisticsMapper.getAssetTypeStatistics(year);
            
            // 从缓存中获取户表数量
            PipeNetworkAssetStatistics.AssetStatistics householdMeter = getHouseholdMeterFromCache();
            
            // 合并所有统计数据
            List<PipeNetworkAssetStatistics.AssetStatistics> allStatistics = new ArrayList<>();
            allStatistics.add(totalPipelineLength);
            allStatistics.addAll(assetTypeStatisticsList);
            
            // 添加户表数据（从缓存获取）
            if (householdMeter != null) {
                allStatistics.add(householdMeter);
            }
            
            // 构建返回结果
            PipeNetworkAssetStatistics result = new PipeNetworkAssetStatistics();
            result.setStatisticsList(allStatistics);
            
            log.info("管网资产及部件统计数据获取成功，统计项数量：{}", allStatistics.size());
            
            return result;
            
        } catch (Exception e) {
            log.error("获取管网资产及部件统计数据失败", e);
            throw new RuntimeException("获取管网资产及部件统计数据失败：" + e.getMessage());
        }
    }
    
    /**
     * 从缓存中获取户表数量
     * @return 户表统计数据，如果缓存中没有则返回null
     */
    private PipeNetworkAssetStatistics.AssetStatistics getHouseholdMeterFromCache() {
        try {
            String cacheKey = "pipe_network_asset:household_meter_count";
            Object cachedCount = redisTemplate.opsForValue().get(cacheKey);
            
            if (cachedCount != null) {
                BigDecimal count = new BigDecimal(cachedCount.toString());
                log.info("从缓存中获取户表数量：{}", count);
                
                return new PipeNetworkAssetStatistics.AssetStatistics()
                    .setAssetName("户表")
                    .setAssetCount(count)
                    .setUnit("个");
            } else {
                log.warn("缓存中没有户表数量数据");
                // 返回默认值0
                return new PipeNetworkAssetStatistics.AssetStatistics()
                    .setAssetName("户表")
                    .setAssetCount(BigDecimal.ZERO)
                    .setUnit("个");
            }
        } catch (Exception e) {
            log.error("从缓存获取户表数量失败", e);
            // 发生异常时返回默认值0
            return new PipeNetworkAssetStatistics.AssetStatistics()
                .setAssetName("户表")
                .setAssetCount(BigDecimal.ZERO)
                .setUnit("个");
        }
    }
}
