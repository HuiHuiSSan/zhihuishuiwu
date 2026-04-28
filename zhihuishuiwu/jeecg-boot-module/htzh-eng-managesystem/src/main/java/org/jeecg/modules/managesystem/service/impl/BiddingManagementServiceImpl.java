package org.jeecg.modules.managesystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.managesystem.entity.BiddingManagement;
import org.jeecg.modules.managesystem.mapper.BiddingManagementMapper;
import org.jeecg.modules.managesystem.service.IBiddingManagementService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 工程招投标管理
 * @Author: jeecg-boot
 * @Date:   2025-07-30
 * @Version: V1.0
 */
@Service
public class BiddingManagementServiceImpl extends ServiceImpl<BiddingManagementMapper, BiddingManagement> implements IBiddingManagementService {

    @Override
    public IPage<BiddingManagement> queryJoin(Page<BiddingManagement> page, QueryWrapper<BiddingManagement> queryWrapper) {
        return baseMapper.queryJoin(page,queryWrapper);
    }
}
