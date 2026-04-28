package org.jeecg.modules.inspection.mapper;

import io.lettuce.core.dynamic.annotation.Param;
import org.apache.ibatis.annotations.Select;
import org.jeecg.modules.inspection.entity.InspectionWaitRepair;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;
import java.util.Map;

/**
 * @Description: 维修等待记录单
 * @Author: jeecg-boot
 * @Date:   2025-07-21
 * @Version: V1.0
 */
public interface InspectionWaitRepairMapper extends BaseMapper<InspectionWaitRepair> {

    @Select("Select count(0) from inspection_wait_repair WHERE task_source = '1'")
    Map<String, Object> getXj();

    @Select("Select count(0) from inspection_wait_repair WHERE task_source = '2'")
    Map<String, Object> getYh();

    @Select("Select count(0) from inspection_wait_repair WHERE task_source = '3'")
    Map<String, Object> getWx();

    @Select("Select count(0) from inspection_wait_repair WHERE task_source = '4'")
    Map<String, Object> getGc();


    @Select("SELECT COUNT(0) as total FROM inspection_wait_repair WHERE task_source = '1' AND apply_date BETWEEN #{startDate} AND #{endDate}")
    Map<String, Object> getFxXj(@Param("startDate") String startDate, @Param("endDate") String endDate);

    @Select("SELECT COUNT(0) as total FROM inspection_wait_repair WHERE task_source = '2' AND apply_date BETWEEN #{startDate} AND #{endDate}")
    Map<String, Object> getFxYh(@Param("startDate") String startDate, @Param("endDate") String endDate);

    @Select("SELECT COUNT(0) as total FROM inspection_wait_repair WHERE task_source = '3' AND apply_date BETWEEN #{startDate} AND #{endDate}")
    Map<String, Object> getFxWx(@Param("startDate") String startDate, @Param("endDate") String endDate);

    @Select("SELECT COUNT(0) as total FROM inspection_wait_repair WHERE task_source = '4' AND apply_date BETWEEN #{startDate} AND #{endDate}")
    Map<String, Object> getFxGc(@Param("startDate") String startDate, @Param("endDate") String endDate);
}
