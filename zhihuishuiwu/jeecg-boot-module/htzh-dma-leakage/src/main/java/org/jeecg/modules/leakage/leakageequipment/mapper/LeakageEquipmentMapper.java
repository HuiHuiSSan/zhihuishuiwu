package org.jeecg.modules.leakage.leakageequipment.mapper;

import java.util.List;

import com.alibaba.fastjson2.JSONObject;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.leakage.leakageequipment.entity.LeakageEquipment;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: leakage_equipment
 * @Author: jeecg-boot
 * @Date:   2025-07-09
 * @Version: V1.0
 */
public interface LeakageEquipmentMapper extends BaseMapper<LeakageEquipment> {

    List<JSONObject> listExist(@Param("dmaId") String dmaId);

    List<JSONObject> listDMADevice(@Param("dmaInfoId") String dmaInfoId);

    List<JSONObject> listNextDMADevice(List<String> collect);
}
