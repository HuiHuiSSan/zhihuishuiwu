package org.jeecg.modules.leakage.dmapoints.service.impl;

import org.jeecg.modules.leakage.dmapoints.entity.LeakageDmaPoints;
import org.jeecg.modules.leakage.dmapoints.mapper.LeakageDmaPointsMapper;
import org.jeecg.modules.leakage.dmapoints.service.ILeakageDmaPointsService;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import java.util.List;

/**
 * @Description: leakage_dma_points
 * @Author: jeecg-boot
 * @Date:   2025-07-11
 * @Version: V1.0
 */
@Service
public class LeakageDmaPointsServiceImpl extends ServiceImpl<LeakageDmaPointsMapper, LeakageDmaPoints> implements ILeakageDmaPointsService {

    @Autowired
    private LeakageDmaPointsMapper leakageDmaPointsMapper;

    @Override
    public IPage<LeakageDmaPoints> pageWithRecordStats(Page<LeakageDmaPoints> page, QueryWrapper<LeakageDmaPoints> queryWrapper) {
        return leakageDmaPointsMapper.selectPageWithRecordStats(page, queryWrapper);
    }

    @Override
    public LeakageDmaPoints selectById(String id) {
        return leakageDmaPointsMapper.selectPointById(id);
    }

    @Override
    public List<LeakageDmaPoints> listWithRecordStats(QueryWrapper<LeakageDmaPoints> queryWrapper) {
        return leakageDmaPointsMapper.selectListWithRecordStats( queryWrapper);
    }

}
