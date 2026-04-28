package org.jeecg.modules.managesystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.managesystem.entity.ProphaseManagement;
import org.jeecg.modules.managesystem.mapper.ProphaseManagementMapper;
import org.jeecg.modules.managesystem.service.IProphaseManagementService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 前期管理
 * @Author: jeecg-boot
 * @Date:   2025-07-30
 * @Version: V1.0
 */
@Service
public class ProphaseManagementServiceImpl extends ServiceImpl<ProphaseManagementMapper, ProphaseManagement> implements IProphaseManagementService {

    @Override
    public IPage<ProphaseManagement> queryJoin(Page<ProphaseManagement> page, QueryWrapper<ProphaseManagement> wrapper, String projectCode) {
        return baseMapper.queryJoin(page,wrapper,projectCode);
    }
}
