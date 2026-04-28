package org.jeecg.modules.managesystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.managesystem.entity.QualityAccident;
import org.jeecg.modules.managesystem.mapper.QualityAccidentMapper;
import org.jeecg.modules.managesystem.service.IQualityAccidentService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 质量事故
 * @Author: jeecg-boot
 * @Date:   2025-08-01
 * @Version: V1.0
 */
@Service
public class QualityAccidentServiceImpl extends ServiceImpl<QualityAccidentMapper, QualityAccident> implements IQualityAccidentService {

    @Override
    public IPage<QualityAccident> queryJoin(Page<QualityAccident> page, QueryWrapper<QualityAccident> queryWrapper) {
        return baseMapper.queryJoin(page, queryWrapper);
    }
}
