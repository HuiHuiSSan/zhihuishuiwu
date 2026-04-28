package org.jeecg.modules.managesystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.managesystem.entity.ActualSpend;
import org.jeecg.modules.managesystem.mapper.ActualSpendMapper;
import org.jeecg.modules.managesystem.service.IActualSpendService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 支付计划子表
 * @Author: jeecg-boot
 * @Date:   2025-08-14
 * @Version: V1.0
 */
@Service
public class ActualSpendServiceImpl extends ServiceImpl<ActualSpendMapper, ActualSpend> implements IActualSpendService {
    @Override
    public IPage<ActualSpend> queryPricesPaymentPageList(Page<ActualSpend> page, QueryWrapper<ActualSpend> queryWrapper,String projectCode) {
        return baseMapper.queryPricesPaymentPageList(page,queryWrapper,projectCode);
    }

    @Override
    public IPage<ActualSpend> queryQuarterPaymentPageList(Page<ActualSpend> page, QueryWrapper<ActualSpend> queryWrapper,String projectCode) {
        return baseMapper.queryQuarterPaymentPageList(page,queryWrapper,projectCode);
    }
}
