package org.jeecg.modules.inspection.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.inspection.entity.InspectionEvaluate;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: 系统/人工评价
 * @Author: jeecg-boot
 * @Date:   2025-07-23
 * @Version: V1.0
 */
public interface IInspectionEvaluateService extends IService<InspectionEvaluate> {

    //考核评价列表
    IPage<InspectionEvaluate> getEvaluateStatByExecutor(Page<InspectionEvaluate> page, InspectionEvaluate evaluate);

}
