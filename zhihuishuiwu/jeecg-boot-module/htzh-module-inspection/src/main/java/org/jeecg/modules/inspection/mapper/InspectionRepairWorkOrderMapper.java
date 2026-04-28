package org.jeecg.modules.inspection.mapper;

import io.lettuce.core.dynamic.annotation.Param;
import org.apache.ibatis.annotations.Select;
import org.jeecg.modules.inspection.entity.InspectionRepairWorkOrder;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @Description: 维修工单
 * @Author: jeecg-boot
 * @Date:   2025-07-22
 * @Version: V1.0
 */
public interface InspectionRepairWorkOrderMapper extends BaseMapper<InspectionRepairWorkOrder> {

    /**
     * 按维修人分组统计
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计结果列表
     */
    @Select({
            "<script>",
            "SELECT ",
            "  repair_by_id,",
            "  repair_by,",
            "  repair_dept,",
            "  COUNT(*) AS total_count,",
            "  SUM(CASE WHEN work_order_state = '2' THEN 1 ELSE 0 END) AS completed_count,",
            "  SUM(CASE WHEN work_order_state IN ('0','1') THEN 1 ELSE 0 END) AS uncompleted_count,",
            "  SUM(CASE WHEN actual_begin_time > plan_begin_time THEN 1 ELSE 0 END) AS timeout_count,",
            "  SUM(CASE WHEN work_order_state = '2' AND actual_begin_time IS NOT NULL AND actual_end_time IS NOT NULL ",
            "       THEN EXTRACT(EPOCH FROM (actual_end_time - actual_begin_time))/3600 ",
            "       ELSE 0 END) AS total_repair_hours",
            "FROM inspection_repair_work_order",
            "WHERE repair_by_id IS NOT NULL AND repair_by IS NOT NULL",
            "  <if test='startTime != null and endTime != null'>",
            "    AND actual_begin_time BETWEEN #{startTime} AND #{endTime}",
            "  </if>",
            "GROUP BY repair_by_id, repair_by, repair_dept",
            "ORDER BY repair_by",
            "</script>"
    })
    List<Map<String, Object>> selectStatsByRepairPerson(@Param("startTime") Date startTime,
                                                        @Param("endTime") Date endTime);
}
