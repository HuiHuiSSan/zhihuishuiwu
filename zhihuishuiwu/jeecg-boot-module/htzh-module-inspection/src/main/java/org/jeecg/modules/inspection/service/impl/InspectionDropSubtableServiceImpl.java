package org.jeecg.modules.inspection.service.impl;

import org.jeecg.modules.inspection.entity.InspectionDropSubtable;
import org.jeecg.modules.inspection.mapper.InspectionDropSubtableMapper;
import org.jeecg.modules.inspection.service.IInspectionDropSubtableService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 巡检项目子表
 * @Author: jeecg-boot
 * @Date:   2025-07-10
 * @Version: V1.0
 */
@Service
public class InspectionDropSubtableServiceImpl extends ServiceImpl<InspectionDropSubtableMapper, InspectionDropSubtable> implements IInspectionDropSubtableService {

    @Autowired
    private InspectionDropSubtableMapper inspectionDropSubtableMapper;

    public int deleteByDropId(String dropId)
    {
        return inspectionDropSubtableMapper.deleteByDropId(dropId);
    }
}
