package org.jeecg.modules.managesystem.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.managesystem.entity.BiddingManagement;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 工程招投标管理
 * @Author: jeecg-boot
 * @Date:   2025-07-30
 * @Version: V1.0
 */
public interface IBiddingManagementService extends IService<BiddingManagement> {
IPage<BiddingManagement> queryJoin(Page<BiddingManagement> page, QueryWrapper<BiddingManagement> queryWrapper);
}
