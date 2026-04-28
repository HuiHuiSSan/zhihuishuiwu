package org.jeecg.modules.leakage.dmainfo.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.jeecg.modules.leakage.dmainfo.entity.LeakageDmaInfo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * @Description: leakage_dma_info
 * @Author: jeecg-boot
 * @Date:   2025-07-08
 * @Version: V1.0
 */
public interface ILeakageDmaInfoService extends IService<LeakageDmaInfo> {

    void add(LeakageDmaInfo leakageDmaInfo);

    void edit(LeakageDmaInfo leakageDmaInfo);

    void delete(String id);

    List<LeakageDmaInfo> listGrade();

    List<LeakageDmaInfo> listWithParentName(QueryWrapper<LeakageDmaInfo> queryWrapper);

    List<LeakageDmaInfo> selectOne(String dmaInfoId);

    /**
     * 获取DMA分区等级统计
     * @return 分区等级统计列表
     */
    List<Map<String, Object>> getDmaZoneLevelStatistics();
}
