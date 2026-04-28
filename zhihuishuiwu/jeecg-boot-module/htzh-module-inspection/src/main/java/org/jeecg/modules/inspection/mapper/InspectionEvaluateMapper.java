package org.jeecg.modules.inspection.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.inspection.entity.InspectionDropProject;
import org.jeecg.modules.inspection.entity.InspectionEvaluate;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * @Description: 系统/人工评价
 * @Author: jeecg-boot
 * @Date:   2025-07-23
 * @Version: V1.0
 */
public interface InspectionEvaluateMapper extends BaseMapper<InspectionEvaluate> {

    //考核评价列表
    IPage<InspectionEvaluate> getEvaluateStatByExecutor(Page<InspectionEvaluate> page, @Param("evaluate") InspectionEvaluate evaluate);

}
