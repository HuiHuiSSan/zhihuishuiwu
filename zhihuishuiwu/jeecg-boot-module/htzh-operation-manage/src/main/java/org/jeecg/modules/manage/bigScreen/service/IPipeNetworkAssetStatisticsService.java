package org.jeecg.modules.manage.bigScreen.service;

import org.jeecg.modules.manage.bigScreen.entity.PipeNetworkAssetStatistics;

/**
 * @Description: 管网资产及部件统计Service接口
 * @Author: jeecg-boot
 * @Date: 2025-01-27
 * @Version: V1.0
 */
public interface IPipeNetworkAssetStatisticsService {

    /**
     * 获取管网资产及部件统计数据
     * @param year 年份（可选）
     * @return 管网资产及部件统计结果
     */
    PipeNetworkAssetStatistics getPipeNetworkAssetStatistics(Integer year);
}
