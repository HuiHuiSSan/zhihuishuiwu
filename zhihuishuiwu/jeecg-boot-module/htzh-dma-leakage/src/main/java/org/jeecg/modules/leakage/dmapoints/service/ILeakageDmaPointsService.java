package org.jeecg.modules.leakage.dmapoints.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.jeecg.modules.leakage.dmapoints.entity.LeakageDmaPoints;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;

/**
 * @Description: leakage_dma_points
 * @Author: jeecg-boot
 * @Date:   2025-07-11
 * @Version: V1.0
 */
public interface ILeakageDmaPointsService extends IService<LeakageDmaPoints> {

    /**
     * 分页查询漏点列表，包含漏点记录统计信息
     * @param page 分页参数
     * @param queryWrapper 查询条件
     * @return 包含统计信息的分页结果
     */
    IPage<LeakageDmaPoints> pageWithRecordStats(Page<LeakageDmaPoints> page, com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<LeakageDmaPoints> queryWrapper);

    LeakageDmaPoints selectById(String id);

    List<LeakageDmaPoints> listWithRecordStats(QueryWrapper<LeakageDmaPoints> queryWrapper);

}
