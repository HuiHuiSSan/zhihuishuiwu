package org.jeecg.modules.leakage.dmainfo.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.leakage.dmainfo.entity.LeakageDmaInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;

/**
 * @Description: leakage_dma_info
 * @Author: jeecg-boot
 * @Date:   2025-07-08
 * @Version: V1.0
 */
public interface LeakageDmaInfoMapper extends BaseMapper<LeakageDmaInfo> {

    List<LeakageDmaInfo> listGrade();
    
    List<LeakageDmaInfo> selectList(@Param("ew") Wrapper<LeakageDmaInfo> queryWrapper);

    List<LeakageDmaInfo> selectInfo(@Param("dmaInfoId") String dmaInfoId);

    /**
     * 获取DMA分区等级统计
     * @return 分区等级统计列表
     */
    List<Map<String, Object>> getDmaZoneLevelStatistics();
}
