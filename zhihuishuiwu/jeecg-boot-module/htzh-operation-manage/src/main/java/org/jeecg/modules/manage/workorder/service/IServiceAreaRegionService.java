package org.jeecg.modules.manage.workorder.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.manage.workorder.entity.ServiceAreaRegion;

import java.util.List;

/**
 * @Description: 片区-行政区划关联 Service
 * @Author: jeecg-boot
 * @Date: 2025-02
 */
public interface IServiceAreaRegionService extends IService<ServiceAreaRegion> {

    List<ServiceAreaRegion> listByAreaId(String areaId);

    boolean bindRegion(String areaId, String regionCode);

    boolean bindRegion(String areaId, String regionCode, String regionNames);

    boolean removeByAreaIdAndRegionCode(String areaId, String regionCode);
}
