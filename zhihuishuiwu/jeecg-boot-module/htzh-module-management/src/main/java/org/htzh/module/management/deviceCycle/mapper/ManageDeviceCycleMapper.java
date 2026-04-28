package org.htzh.module.management.deviceCycle.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.htzh.module.management.deviceCycle.entity.ManageDeviceCycle;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.htzh.module.management.deviceCycle.entity.ManageDeviceCycleVO;

/**
 * @Description: 设备周期管理
 * @Author: jeecg-boot
 * @Date:   2025-07-09
 * @Version: V1.0
 */
public interface ManageDeviceCycleMapper extends BaseMapper<ManageDeviceCycle> {

    IPage<ManageDeviceCycleVO> selectDeviceCycleWithDevice(Page<?> page,
                                                           @Param(Constants.WRAPPER) Wrapper<ManageDeviceCycle> wrapper);

}
