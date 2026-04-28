package org.jeecg.modules.manage.bigScreen.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.manage.bigScreen.entity.PipeNetworkAssetStatistics;

import java.util.List;

/**
 * @Description: 管网资产及部件统计Mapper
 * @Author: jeecg-boot
 * @Date: 2025-01-27
 * @Version: V1.0
 */
@Mapper
public interface PipeNetworkAssetStatisticsMapper extends BaseMapper<Object> {

    /**
     * 获取管网总长度统计
     * @param year 年份（可选）
     * @return 管网总长度统计
     */
    PipeNetworkAssetStatistics.AssetStatistics getTotalPipelineLength(@Param("year") Integer year);

    /**
     * 按资产类型统计管网资产数量
     * @param year 年份（可选）
     * @return 资产类型统计列表
     */
    List<PipeNetworkAssetStatistics.AssetStatistics> getAssetTypeStatistics(@Param("year") Integer year);
}
