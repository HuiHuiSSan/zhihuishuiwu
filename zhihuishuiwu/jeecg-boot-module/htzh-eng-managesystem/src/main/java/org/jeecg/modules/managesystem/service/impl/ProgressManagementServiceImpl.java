package org.jeecg.modules.managesystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.managesystem.entity.ProgressManagement;
import org.jeecg.modules.managesystem.mapper.ProgressManagementMapper;
import org.jeecg.modules.managesystem.service.IProgressManagementService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 进度管理
 * @Author: jeecg-boot
 * @Date:   2025-07-30
 * @Version: V1.0
 */
@Service
public class ProgressManagementServiceImpl extends ServiceImpl<ProgressManagementMapper, ProgressManagement> implements IProgressManagementService {

    @Override
    public IPage<ProgressManagement> queryJoin(Page<ProgressManagement> page, QueryWrapper<ProgressManagement> wrapper) {
        return baseMapper.queryJoin(page,wrapper);
    }
}
