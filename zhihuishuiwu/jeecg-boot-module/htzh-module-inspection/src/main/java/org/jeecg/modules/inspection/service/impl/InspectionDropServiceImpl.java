package org.jeecg.modules.inspection.service.impl;

import lombok.val;
import org.jeecg.modules.inspection.entity.InspectionDrop;
import org.jeecg.modules.inspection.entity.InspectionDropSubtable;
import org.jeecg.modules.inspection.mapper.InspectionDropMapper;
import org.jeecg.modules.inspection.mapper.InspectionDropSubtableMapper;
import org.jeecg.modules.inspection.service.IInspectionDropService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

/**
 * @Description: 巡检点
 * @Author: jeecg-boot
 * @Date:   2025-07-10
 * @Version: V1.0
 */
@Service
public class InspectionDropServiceImpl extends ServiceImpl<InspectionDropMapper, InspectionDrop> implements IInspectionDropService {

    @Autowired
    private InspectionDropSubtableMapper inspectionDropSubtableMapper;

    /**
     * 查询巡查点---主键id
     *
     * @param id 主键
     * @return 巡查点
     */
    @Override
    public InspectionDrop getDataById(String id) {
        final InspectionDrop dataById = baseMapper.getDataById(id);
        InspectionDropSubtable subtable = new InspectionDropSubtable();
        subtable.setDropId(id);
        subtable.setDropCode(dataById.getDropCode());
        subtable.setDropName(dataById.getDropName());
        final List<InspectionDropSubtable> subtableList = inspectionDropSubtableMapper.getDataList(subtable);
        dataById.setDropSubtableList(subtableList);
        return dataById;
    }
}
