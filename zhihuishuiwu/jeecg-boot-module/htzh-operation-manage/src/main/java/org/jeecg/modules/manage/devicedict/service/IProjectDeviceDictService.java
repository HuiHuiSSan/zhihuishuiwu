package org.jeecg.modules.manage.devicedict.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.manage.devicedict.entity.ProjectDeviceDict;

/**
 * @Description: project_device_dict
 * @Author: jeecg-boot
 * @Date:   2025-07-01
 * @Version: V1.0
 */
public interface IProjectDeviceDictService extends IService<ProjectDeviceDict> {

    /**
     * 检查字段名称是否已存在
     * @param projectTypeId 工程类型ID
     * @param dictName 字段名称
     * @param excludeId 排除的ID（用于修改时排除自身）
     * @return true-已存在，false-不存在
     */
    boolean checkDictNameExists(String projectTypeId, String dictName, String excludeId);
}
