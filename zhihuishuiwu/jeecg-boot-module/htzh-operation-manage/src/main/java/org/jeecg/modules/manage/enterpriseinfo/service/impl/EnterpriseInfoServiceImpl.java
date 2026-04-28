package org.jeecg.modules.manage.enterpriseinfo.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.modules.manage.enterpriseinfo.entity.EnterpriseInfo;
import org.jeecg.modules.manage.enterpriseinfo.mapper.EnterpriseInfoMapper;
import org.jeecg.modules.manage.enterpriseinfo.service.IEnterpriseInfoService;
import org.springframework.stereotype.Service;

/**
 * @Description: enterprise_info
 * @Author: jeecg-boot
 * @Date: 2025-11-13
 * @Version: V1.0
 */
@Service
public class EnterpriseInfoServiceImpl extends ServiceImpl<EnterpriseInfoMapper, EnterpriseInfo> implements IEnterpriseInfoService {

    @Override
    public EnterpriseInfo fetchLatest() {
        return lambdaQuery()
                .eq(EnterpriseInfo::getStatus, "1")
                .orderByDesc(EnterpriseInfo::getUpdateTime)
                .orderByDesc(EnterpriseInfo::getCreateTime)
                .last("limit 1")
                .one();
    }

    @Override
    public void disableOthers(String excludeId) {
        if (excludeId == null) {
            lambdaUpdate()
                    .set(EnterpriseInfo::getStatus, "0")
                    .update();
        } else {
            lambdaUpdate()
                    .ne(EnterpriseInfo::getId, excludeId)
                    .set(EnterpriseInfo::getStatus, "0")
                    .update();
        }
    }
}


