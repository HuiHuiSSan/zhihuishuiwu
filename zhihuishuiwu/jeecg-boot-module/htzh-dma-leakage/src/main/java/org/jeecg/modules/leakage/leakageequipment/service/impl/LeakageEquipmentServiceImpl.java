package org.jeecg.modules.leakage.leakageequipment.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.jeecg.modules.leakage.dmainfo.entity.LeakageDmaInfo;
import org.jeecg.modules.leakage.dmainfo.service.ILeakageDmaInfoService;
import org.jeecg.modules.leakage.dmaproject.entity.LeakageDmaProject;
import org.jeecg.modules.leakage.leakageequipment.entity.LeakageEquipment;
import org.jeecg.modules.leakage.leakageequipment.mapper.LeakageEquipmentMapper;
import org.jeecg.modules.leakage.leakageequipment.service.ILeakageEquipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description: leakage_equipment
 * @Author: jeecg-boot
 * @Date:   2025-07-09
 * @Version: V1.0
 */
@Service
public class LeakageEquipmentServiceImpl extends ServiceImpl<LeakageEquipmentMapper, LeakageEquipment> implements ILeakageEquipmentService {


    @Autowired
    private LeakageEquipmentMapper leakageEquipmentMapper;

    @Autowired
    private ILeakageDmaInfoService leakageDmaInfoService;
    @Override
    public List<JSONObject> listExist(String dmaId) {
       return leakageEquipmentMapper.listExist(dmaId);

    }

    @Override
    public Map<String, List<JSONObject>> listDMADeviceAndNext(String dmaInfoId) {
        HashMap<String, List<JSONObject>> map = new HashMap<>();
        List<JSONObject> listDMADevice = leakageEquipmentMapper.listDMADevice(dmaInfoId);
        List<LeakageDmaInfo> list = leakageDmaInfoService.selectOne(dmaInfoId);
        if (list.size()>0){
            List<String> collect = list.stream()
                    .map(LeakageDmaInfo::getId)
                    .distinct()
                    .collect(Collectors.toList());
            List<JSONObject> listNextDMADevice = leakageEquipmentMapper.listNextDMADevice(collect);
            map.put("listNextDMADevice",listNextDMADevice);
        }

        map.put("listDMADevice",listDMADevice);
        return map;


    }
}
