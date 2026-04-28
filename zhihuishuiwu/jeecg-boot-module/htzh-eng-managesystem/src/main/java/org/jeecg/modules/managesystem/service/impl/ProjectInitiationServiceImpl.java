package org.jeecg.modules.managesystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.managesystem.entity.ProjectInitiation;
import org.jeecg.modules.managesystem.mapper.ProjectInitiationMapper;
import org.jeecg.modules.managesystem.service.IProjectInitiationService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 计划项目台账
 * @Author: jeecg-boot
 * @Date:   2025-07-29
 * @Version: V1.0
 */
@Service
public class ProjectInitiationServiceImpl extends ServiceImpl<ProjectInitiationMapper, ProjectInitiation> implements IProjectInitiationService {

    @Override
    public IPage<ProjectInitiation> queryJoin(Page<ProjectInitiation> page, QueryWrapper<ProjectInitiation> queryWrapper) {
        return baseMapper.queryJoin(page,queryWrapper);
    }
}
