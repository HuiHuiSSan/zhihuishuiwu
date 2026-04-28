package org.jeecg.modules.managesystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.managesystem.entity.QualityImprovement;
import org.jeecg.modules.managesystem.mapper.QualityImprovementMapper;
import org.jeecg.modules.managesystem.service.IQualityImprovementService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 质量整改
 * @Author: jeecg-boot
 * @Date:   2025-08-01
 * @Version: V1.0
 */
@Service
public class QualityImprovementServiceImpl extends ServiceImpl<QualityImprovementMapper, QualityImprovement> implements IQualityImprovementService {

    @Override
    public IPage<QualityImprovement> queryJoin(Page<QualityImprovement> page, QueryWrapper<QualityImprovement> wrapper) {
        return baseMapper.queryJoin(page, wrapper);
    }
}
