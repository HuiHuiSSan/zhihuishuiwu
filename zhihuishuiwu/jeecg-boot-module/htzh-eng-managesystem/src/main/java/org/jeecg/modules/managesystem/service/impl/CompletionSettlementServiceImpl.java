package org.jeecg.modules.managesystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.managesystem.entity.CompletionSettlement;
import org.jeecg.modules.managesystem.mapper.CompletionSettlementMapper;
import org.jeecg.modules.managesystem.service.ICompletionSettlementService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 竣工结算
 * @Author: jeecg-boot
 * @Date:   2025-08-04
 * @Version: V1.0
 */
@Service
public class CompletionSettlementServiceImpl extends ServiceImpl<CompletionSettlementMapper, CompletionSettlement> implements ICompletionSettlementService {

    @Override
    public IPage<CompletionSettlement> queryJoin(Page<CompletionSettlement> page, QueryWrapper<CompletionSettlement> wrapper) {
        return baseMapper.queryJoin(page, wrapper);
    }
}
