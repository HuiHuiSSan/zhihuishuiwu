package org.htzh.module.management.deviceCycle.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.htzh.module.management.deviceCycle.entity.ManageDeviceCycle;
import com.baomidou.mybatisplus.extension.service.IService;
import org.htzh.module.management.deviceCycle.entity.ManageDeviceCycleVO;

/**
 * @Description: 设备周期管理
 * @Author: jeecg-boot
 * @Date:   2025-07-09
 * @Version: V1.0
 */
public interface IManageDeviceCycleService extends IService<ManageDeviceCycle> {

    IPage<ManageDeviceCycleVO> selectDeviceCycleWithDevice(Page<ManageDeviceCycle> page, QueryWrapper<ManageDeviceCycle> queryWrapper);
}
