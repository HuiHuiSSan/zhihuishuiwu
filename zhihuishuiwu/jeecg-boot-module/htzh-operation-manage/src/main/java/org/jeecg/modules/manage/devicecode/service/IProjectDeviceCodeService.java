package org.jeecg.modules.manage.devicecode.service;

import org.jeecg.modules.manage.devicecode.entity.ProjectDeviceCode;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: project_device_code
 * @Author: jeecg-boot
 * @Date:   2025-07-02
 * @Version: V1.0
 */
public interface IProjectDeviceCodeService extends IService<ProjectDeviceCode> {

    /**
     * 检查字段名称是否已存在
     * @param codeName 字段名称
     * @param excludeId 排除的ID（用于修改时排除自身）
     * @return true-已存在，false-不存在
     */
    boolean checkCodeNameExists(String codeName, String excludeId);

    /**
     * 检查字段值是否已存在
     * @param codeValue 字段值
     * @param excludeId 排除的ID（用于修改时排除自身）
     * @return true-已存在，false-不存在
     */
    boolean checkCodeValueExists(String codeValue, String excludeId);
}
