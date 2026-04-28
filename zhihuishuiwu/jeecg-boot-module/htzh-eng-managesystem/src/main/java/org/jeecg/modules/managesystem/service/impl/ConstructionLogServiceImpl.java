package org.jeecg.modules.managesystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.managesystem.entity.ConstructionLog;
import org.jeecg.modules.managesystem.mapper.ConstructionLogMapper;
import org.jeecg.modules.managesystem.service.IConstructionLogService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 施工日志
 * @Author: jeecg-boot
 * @Date:   2025-08-05
 * @Version: V1.0
 */
@Service
public class ConstructionLogServiceImpl extends ServiceImpl<ConstructionLogMapper, ConstructionLog> implements IConstructionLogService {

    @Override
    public IPage<ConstructionLog> queryJoin(Page<ConstructionLog> page, QueryWrapper<ConstructionLog> wrapper) {
        return baseMapper.queryJoin(page,wrapper);
    }
}
