package org.jeecg.modules.managesystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.managesystem.entity.QualityImplementation;
import org.jeecg.modules.managesystem.mapper.QualityImplementationMapper;
import org.jeecg.modules.managesystem.service.IQualityImplementationService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 质量计划
 * @Author: jeecg-boot
 * @Date:   2025-07-31
 * @Version: V1.0
 */
@Service
public class QualityImplementationServiceImpl extends ServiceImpl<QualityImplementationMapper, QualityImplementation> implements IQualityImplementationService {

    @Override
    public IPage<QualityImplementation> queryJoin(Page<QualityImplementation> page, QueryWrapper<QualityImplementation> wrapper) {
        return baseMapper.queryJoin(page, wrapper);
    }
}
