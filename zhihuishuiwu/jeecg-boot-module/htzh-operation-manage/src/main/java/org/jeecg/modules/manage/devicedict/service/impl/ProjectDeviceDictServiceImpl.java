package org.jeecg.modules.manage.devicedict.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.jeecg.modules.manage.devicedict.entity.ProjectDeviceDict;
import org.jeecg.modules.manage.devicedict.mapper.ProjectDeviceDictMapper;
import org.jeecg.modules.manage.devicedict.service.IProjectDeviceDictService;
import org.springframework.stereotype.Service;
import org.jeecg.common.util.oConvertUtils;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: project_device_dict
 * @Author: jeecg-boot
 * @Date:   2025-07-01
 * @Version: V1.0
 */
@Service
public class ProjectDeviceDictServiceImpl extends ServiceImpl<ProjectDeviceDictMapper, ProjectDeviceDict> implements IProjectDeviceDictService {

    @Override
    public boolean checkDictNameExists(String projectTypeId, String dictName, String excludeId) {
        QueryWrapper<ProjectDeviceDict> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("project_type_id", projectTypeId)
                   .eq("dict_name", dictName);
        
        // 如果是修改操作，需要排除当前记录
        if (oConvertUtils.isNotEmpty(excludeId)) {
            queryWrapper.ne("id", excludeId);
        }
        
        return this.count(queryWrapper) > 0;
    }
}
