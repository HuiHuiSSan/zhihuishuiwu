package org.jeecg.modules.leakage.dmapoints.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.leakage.dmapoints.entity.LeakageDmaPoints;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

/**
 * @Description: leakage_dma_points
 * @Author: jeecg-boot
 * @Date:   2025-07-11
 * @Version: V1.0
 */
public interface LeakageDmaPointsMapper extends BaseMapper<LeakageDmaPoints> {

    /**
     * 分页查询漏点列表，包含漏点记录统计信息
     * @param page 分页参数
     * @param queryWrapper 查询条件
     * @return 包含统计信息的分页结果
     */
    IPage<LeakageDmaPoints> selectPageWithRecordStats(IPage<LeakageDmaPoints> page, @Param("ew") QueryWrapper<LeakageDmaPoints> queryWrapper);

    LeakageDmaPoints selectPointById(@Param("id") String id);

    List<LeakageDmaPoints> selectListWithRecordStats(@Param("ew") QueryWrapper<LeakageDmaPoints> queryWrapper);
}
