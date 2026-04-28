package org.jeecg.modules.manage.workorder.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.manage.workorder.entity.HotlineRegistration;

public interface IHotlineRegistrationService extends IService<HotlineRegistration> {

    /**
     * 生成热线工单编号，格式：RX + yyyyMMdd + 4位序号，如 RX202511070001
     */
    String generateWorkOrderNo();
}

