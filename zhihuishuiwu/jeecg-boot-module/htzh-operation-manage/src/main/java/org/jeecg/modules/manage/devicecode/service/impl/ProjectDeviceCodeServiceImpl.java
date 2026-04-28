package org.jeecg.modules.manage.devicecode.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.jeecg.modules.manage.devicecode.entity.ProjectDeviceCode;
import org.jeecg.modules.manage.devicecode.mapper.ProjectDeviceCodeMapper;
import org.jeecg.modules.manage.devicecode.service.IProjectDeviceCodeService;
import org.springframework.stereotype.Service;
import org.jeecg.common.util.oConvertUtils;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: project_device_code
 * @Author: jeecg-boot
 * @Date:   2025-07-02
 * @Version: V1.0
 */
@Service
public class ProjectDeviceCodeServiceImpl extends ServiceImpl<ProjectDeviceCodeMapper, ProjectDeviceCode> implements IProjectDeviceCodeService {

    @Override
    public boolean checkCodeNameExists(String codeName, String excludeId) {
        QueryWrapper<ProjectDeviceCode> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("code_name", codeName);
        
        // 如果是修改操作，需要排除当前记录
        if (oConvertUtils.isNotEmpty(excludeId)) {
            queryWrapper.ne("id", excludeId);
        }
        
        return this.count(queryWrapper) > 0;
    }

    @Override
    public boolean checkCodeValueExists(String codeValue, String excludeId) {
        QueryWrapper<ProjectDeviceCode> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("code_value", codeValue);
        
        // 如果是修改操作，需要排除当前记录
        if (oConvertUtils.isNotEmpty(excludeId)) {
            queryWrapper.ne("id", excludeId);
        }
        
        return this.count(queryWrapper) > 0;
    }
}
