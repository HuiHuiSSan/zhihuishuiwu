package org.jeecg.modules.managesystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.managesystem.entity.QualityAcceptance;
import org.jeecg.modules.managesystem.mapper.QualityAcceptanceMapper;
import org.jeecg.modules.managesystem.service.IQualityAcceptanceService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 质量验收
 * @Author: jeecg-boot
 * @Date:   2025-07-31
 * @Version: V1.0
 */
@Service
public class QualityAcceptanceServiceImpl extends ServiceImpl<QualityAcceptanceMapper, QualityAcceptance> implements IQualityAcceptanceService {

    @Override
    public IPage<QualityAcceptance> queryJoin(Page<QualityAcceptance> page, QueryWrapper<QualityAcceptance> queryWrapper) {
        return baseMapper.queryJoin(page,queryWrapper);
    }
}
