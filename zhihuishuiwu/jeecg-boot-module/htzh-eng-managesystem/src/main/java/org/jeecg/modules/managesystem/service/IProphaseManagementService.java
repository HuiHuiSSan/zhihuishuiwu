package org.jeecg.modules.managesystem.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.managesystem.entity.ProphaseManagement;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 前期管理
 * @Author: jeecg-boot
 * @Date:   2025-07-30
 * @Version: V1.0
 */
public interface IProphaseManagementService extends IService<ProphaseManagement> {

    IPage<ProphaseManagement> queryJoin(Page<ProphaseManagement> page, QueryWrapper<ProphaseManagement> wrapper, String projectCode);
}
