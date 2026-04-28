package org.jeecg.modules.manage.workorder.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.manage.workorder.entity.ServiceAreaUser;
import org.jeecg.modules.manage.workorder.entity.ServiceAreaUserVo;
import org.jeecg.modules.manage.workorder.mapper.ServiceAreaUserMapper;
import org.jeecg.modules.manage.workorder.service.IServiceAreaUserService;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @Description: 片区负责人 ServiceImpl
 * @Author: jeecg-boot
 * @Date: 2025-02
 * @Version: V1.0
 */
@Service
public class ServiceAreaUserServiceImpl extends ServiceImpl<ServiceAreaUserMapper, ServiceAreaUser> implements IServiceAreaUserService {

    @Override
    public List<ServiceAreaUserVo> listUserByAreaId(String areaId) {
        return baseMapper.listUserByAreaId(areaId);
    }

    @Override
    public boolean bindUser(String areaId, String userId) {
        long count = lambdaQuery()
            .eq(ServiceAreaUser::getAreaId, areaId)
            .eq(ServiceAreaUser::getUserId, userId)
            .count();
        if (count > 0) {
            return true;
        }
        ServiceAreaUser entity = new ServiceAreaUser();
        entity.setAreaId(areaId);
        entity.setUserId(userId);
        entity.setCreateTime(new Date());
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (loginUser != null) {
            entity.setCreateBy(loginUser.getUsername());
        }
        return save(entity);
    }

    @Override
    public boolean removeByAreaIdAndUserId(String areaId, String userId) {
        LambdaQueryWrapper<ServiceAreaUser> q = new LambdaQueryWrapper<>();
        q.eq(ServiceAreaUser::getAreaId, areaId).eq(ServiceAreaUser::getUserId, userId);
        return remove(q);
    }
}
