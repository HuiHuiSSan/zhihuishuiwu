package org.jeecg.modules.managesystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.managesystem.entity.QualityRewards;
import org.jeecg.modules.managesystem.mapper.QualityRewardsMapper;
import org.jeecg.modules.managesystem.service.IQualityRewardsService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 质量奖惩
 * @Author: jeecg-boot
 * @Date:   2025-08-01
 * @Version: V1.0
 */
@Service
public class QualityRewardsServiceImpl extends ServiceImpl<QualityRewardsMapper, QualityRewards> implements IQualityRewardsService {

    @Override
    public IPage<QualityRewards> queryJoin(Page<QualityRewards> page, QueryWrapper<QualityRewards> queryWrapper) {
        return baseMapper.queryJoin(page,queryWrapper);
    }
}
