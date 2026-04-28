package org.jeecg.modules.manage.workorder.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.manage.workorder.entity.ServiceAreaRegion;
import org.jeecg.modules.manage.workorder.mapper.ServiceAreaRegionMapper;
import org.jeecg.modules.manage.workorder.service.IServiceAreaRegionService;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @Description: 片区-行政区划关联 ServiceImpl
 * @Author: jeecg-boot
 * @Date: 2025-02
 */
@Service
public class ServiceAreaRegionServiceImpl extends ServiceImpl<ServiceAreaRegionMapper, ServiceAreaRegion> implements IServiceAreaRegionService {

    @Override
    public List<ServiceAreaRegion> listByAreaId(String areaId) {
        return lambdaQuery().eq(ServiceAreaRegion::getAreaId, areaId).orderByDesc(ServiceAreaRegion::getCreateTime).list();
    }

    @Override
    public boolean bindRegion(String areaId, String regionCode) {
        return bindRegion(areaId, regionCode, null);
    }

    @Override
    public boolean bindRegion(String areaId, String regionCode, String regionNames) {
        ServiceAreaRegion existing = lambdaQuery()
            .eq(ServiceAreaRegion::getAreaId, areaId)
            .eq(ServiceAreaRegion::getRegionCode, regionCode)
            .one();
        if (existing != null) {
            existing.setRegionNames(regionNames);
            return updateById(existing);
        }
        ServiceAreaRegion entity = new ServiceAreaRegion();
        entity.setAreaId(areaId);
        entity.setRegionCode(regionCode);
        entity.setRegionNames(regionNames);
        entity.setCreateTime(new Date());
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (loginUser != null) {
            entity.setCreateBy(loginUser.getUsername());
        }
        return save(entity);
    }

    @Override
    public boolean removeByAreaIdAndRegionCode(String areaId, String regionCode) {
        return remove(new LambdaQueryWrapper<ServiceAreaRegion>()
            .eq(ServiceAreaRegion::getAreaId, areaId)
            .eq(ServiceAreaRegion::getRegionCode, regionCode));
    }
}
