package org.jeecg.modules.inspection.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.inspection.entity.InspectionScheduling;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 排班管理
 * @Author: jeecg-boot
 * @Date:   2025-07-14
 * @Version: V1.0
 */
public interface IInspectionSchedulingService extends IService<InspectionScheduling> {

    //我的值班列表
    IPage<InspectionScheduling> getMyDutyList(Page<InspectionScheduling> page, InspectionScheduling scheduling);
}
