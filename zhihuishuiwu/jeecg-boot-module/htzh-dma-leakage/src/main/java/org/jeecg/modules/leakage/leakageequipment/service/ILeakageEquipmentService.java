package org.jeecg.modules.leakage.leakageequipment.service;

import com.alibaba.fastjson2.JSONObject;
import org.jeecg.modules.leakage.leakageequipment.entity.LeakageEquipment;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * @Description: leakage_equipment
 * @Author: jeecg-boot
 * @Date:   2025-07-09
 * @Version: V1.0
 */
public interface ILeakageEquipmentService extends IService<LeakageEquipment> {

    List<JSONObject> listExist(String dmaInfoId);

    Map<String, List<JSONObject>> listDMADeviceAndNext(String dmaInfoId);
}
