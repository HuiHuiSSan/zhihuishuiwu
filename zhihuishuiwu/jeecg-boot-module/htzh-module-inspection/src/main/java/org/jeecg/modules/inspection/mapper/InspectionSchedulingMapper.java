package org.jeecg.modules.inspection.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.inspection.entity.InspectionScheduling;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * @Description: 排班管理
 * @Author: jeecg-boot
 * @Date:   2025-07-14
 * @Version: V1.0
 */
public interface InspectionSchedulingMapper extends BaseMapper<InspectionScheduling> {

    List<InspectionScheduling> getDataList(InspectionScheduling inspectionScheduling);

    //我的值班列表
    IPage<InspectionScheduling> getMyDutyList(Page<InspectionScheduling> page, @Param("scheduling") InspectionScheduling scheduling);

}
