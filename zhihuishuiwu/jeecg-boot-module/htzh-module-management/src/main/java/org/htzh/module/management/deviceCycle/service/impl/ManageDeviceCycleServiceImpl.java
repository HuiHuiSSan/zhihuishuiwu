package org.htzh.module.management.deviceCycle.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.htzh.module.management.deviceCycle.entity.ManageDeviceCycle;
import org.htzh.module.management.deviceCycle.entity.ManageDeviceCycleVO;
import org.htzh.module.management.deviceCycle.mapper.ManageDeviceCycleMapper;
import org.htzh.module.management.deviceCycle.service.IManageDeviceCycleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 设备周期管理
 * @Author: jeecg-boot
 * @Date:   2025-07-09
 * @Version: V1.0
 */
@Service
public class ManageDeviceCycleServiceImpl extends ServiceImpl<ManageDeviceCycleMapper, ManageDeviceCycle> implements IManageDeviceCycleService {

    @Autowired
    private ManageDeviceCycleMapper manageDeviceCycleMapper;

    @Override
    public IPage<ManageDeviceCycleVO> selectDeviceCycleWithDevice(Page<ManageDeviceCycle> page, QueryWrapper<ManageDeviceCycle> queryWrapper){
        return manageDeviceCycleMapper.selectDeviceCycleWithDevice(page,queryWrapper);
    };

}
