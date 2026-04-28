package org.jeecg.modules.managesystem.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.managesystem.entity.ConstructionLog;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 施工日志
 * @Author: jeecg-boot
 * @Date:   2025-08-05
 * @Version: V1.0
 */
public interface IConstructionLogService extends IService<ConstructionLog> {
IPage<ConstructionLog> queryJoin (Page<ConstructionLog> page, QueryWrapper<ConstructionLog> wrapper);
}
