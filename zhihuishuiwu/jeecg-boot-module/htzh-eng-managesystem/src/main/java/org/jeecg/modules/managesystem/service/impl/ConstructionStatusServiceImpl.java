package org.jeecg.modules.managesystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.managesystem.entity.ConstructionStatus;
import org.jeecg.modules.managesystem.mapper.ConstructionStatusMapper;
import org.jeecg.modules.managesystem.service.IConstructionStatusService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 施工任务表
 * @Author: jeecg-boot
 * @Date:   2025-08-05
 * @Version: V1.0
 */
@Service
public class ConstructionStatusServiceImpl extends ServiceImpl<ConstructionStatusMapper, ConstructionStatus> implements IConstructionStatusService {

    @Override
    public IPage<ConstructionStatus> queryJoin(Page<ConstructionStatus> page, QueryWrapper<ConstructionStatus> wrapper) {
        return baseMapper.queryJoin(page,wrapper);
    }
}
