package org.jeecg.modules.manage.workorder.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.manage.workorder.entity.ServiceAreaUser;
import org.jeecg.modules.manage.workorder.entity.ServiceAreaUserVo;

import java.util.List;

/**
 * @Description: 片区负责人 Service
 * @Author: jeecg-boot
 * @Date: 2025-02
 * @Version: V1.0
 */
public interface IServiceAreaUserService extends IService<ServiceAreaUser> {

    List<ServiceAreaUserVo> listUserByAreaId(String areaId);

    boolean bindUser(String areaId, String userId);

    boolean removeByAreaIdAndUserId(String areaId, String userId);
}
