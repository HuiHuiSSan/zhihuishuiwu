package org.jeecg.modules.manage.enterpriseinfo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.manage.enterpriseinfo.entity.EnterpriseInfo;

/**
 * @Description: enterprise_info
 * @Author: jeecg-boot
 * @Date: 2025-11-13
 * @Version: V1.0
 */
public interface IEnterpriseInfoService extends IService<EnterpriseInfo> {

    /**
     * 获取最新的企业简介信息
     *
     * @return EnterpriseInfo
     */
    EnterpriseInfo fetchLatest();

    /**
     * 将除指定ID外的所有企业信息设为停用状态
     *
     * @param excludeId 需要保留启用状态的ID
     */
    void disableOthers(String excludeId);
}


