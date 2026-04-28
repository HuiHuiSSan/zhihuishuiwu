package org.jeecg.modules.managesystem.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.managesystem.entity.ProjectInitiation;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 计划项目台账
 * @Author: jeecg-boot
 * @Date:   2025-07-29
 * @Version: V1.0
 */
public interface IProjectInitiationService extends IService<ProjectInitiation> {

    IPage<ProjectInitiation>queryJoin(Page<ProjectInitiation> page, QueryWrapper<ProjectInitiation> queryWrapper);
}
