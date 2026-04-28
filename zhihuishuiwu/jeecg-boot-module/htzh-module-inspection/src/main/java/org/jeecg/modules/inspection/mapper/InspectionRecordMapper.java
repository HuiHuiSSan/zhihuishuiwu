package org.jeecg.modules.inspection.mapper;

import io.lettuce.core.dynamic.annotation.Param;
import org.apache.ibatis.annotations.Select;
import org.jeecg.modules.inspection.entity.InspectionRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @Description: 巡检记录
 * @Author: jeecg-boot
 * @Date:   2025-07-15
 * @Version: V1.0
 */
public interface InspectionRecordMapper extends BaseMapper<InspectionRecord> {

    @Select("SELECT " +
            "   EXTRACT(MONTH FROM planned_end_time)::integer AS month, " +
            "   COUNT(*) AS totalCount, " +
            "   SUM(CASE WHEN task_status IN ('1','6') THEN 1 ELSE 0 END) AS completedCount " +
            "FROM inspection_record " +
            "WHERE " +
            "   EXTRACT(YEAR FROM planned_end_time) = EXTRACT(YEAR FROM CURRENT_DATE) " +
            "GROUP BY EXTRACT(MONTH FROM planned_end_time) " +
            "ORDER BY month")
    List<Map<String, Object>> selectMonthlyStats();

    /**
     * 巡检任务趋势
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计结果列表
     */
    @Select({
            "<script>",
            "<choose>",
            "  <when test='rangeType == \"MONTHLY\"'>",
            "    SELECT ",
            "      EXTRACT(YEAR FROM actual_start_time)::integer as year,",
            "      EXTRACT(MONTH FROM actual_start_time)::integer as month,",
            "      COALESCE(COUNT(*), 0) as totalCount,",
            "      COALESCE(SUM(CASE WHEN task_status IN ('1','6') THEN 1 ELSE 0 END), 0) as completedCount",
            "    FROM inspection_record",
            "    WHERE actual_start_time IS NOT NULL",
            "    <if test='startTime != null and endTime != null'>",
            "      AND actual_start_time BETWEEN #{startTime} AND #{endTime}",
            "    </if>",
            "    GROUP BY EXTRACT(YEAR FROM actual_start_time), EXTRACT(MONTH FROM actual_start_time)",
            "    ORDER BY year, month",
            "  </when>",
            "  <when test='rangeType == \"DAILY\"'>",
            "    SELECT ",
            "      TO_CHAR(actual_start_time, 'YYYY-MM-DD') as day,",
            "      COALESCE(COUNT(*), 0) as totalCount,",
            "      COALESCE(SUM(CASE WHEN task_status IN ('1','6') THEN 1 ELSE 0 END), 0) as completedCount",
            "    FROM inspection_record",
            "    WHERE actual_start_time IS NOT NULL",
            "    <if test='startTime != null and endTime != null'>",
            "      AND actual_start_time BETWEEN #{startTime} AND #{endTime}",
            "    </if>",
            "    GROUP BY TO_CHAR(actual_start_time, 'YYYY-MM-DD')",
            "    ORDER BY day",
            "  </when>",
            "  <otherwise>",
            "    SELECT ",
            "      EXTRACT(YEAR FROM actual_start_time)::integer as year,",
            "      EXTRACT(MONTH FROM actual_start_time)::integer as month,",
            "      COALESCE(COUNT(*), 0) as totalCount,",
            "      COALESCE(SUM(CASE WHEN task_status IN ('1','6') THEN 1 ELSE 0 END), 0) as completedCount",
            "    FROM inspection_record",
            "    WHERE actual_start_time IS NOT NULL",
            "    <if test='startTime != null and endTime != null'>",
            "      AND actual_start_time BETWEEN #{startTime} AND #{endTime}",
            "    </if>",
            "    GROUP BY EXTRACT(YEAR FROM actual_start_time), EXTRACT(MONTH FROM actual_start_time)",
            "    ORDER BY year, month",
            "  </otherwise>",
            "</choose>",
            "</script>"
    })
    List<Map<String, Object>> selectStatsByTimeRange(@Param("startTime") Date startTime,
                                                     @Param("endTime") Date endTime,
                                                     @Param("rangeType") String rangeType);

    /**
     * 巡检任务统计表
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计结果列表
     */
    @Select({
            "<script>",
            "SELECT ",
            "  inspection_id,",
            "  MAX(inspection_by) AS inspection_by,",
            "  MAX(inspection_dept_name) AS inspection_dept_name,",
            "  COUNT(*) AS total_count,",
            "  SUM(CASE WHEN task_status IN ('1','6') THEN 1 ELSE 0 END) AS completed_count,",
            "  SUM(CASE WHEN task_status IN ('0','2','3','4') THEN 1 ELSE 0 END) AS uncompleted_count,",
            "  SUM(CASE WHEN actual_start_time > planned_start_time THEN 1 ELSE 0 END) AS timeout_count,",
            "  SUM(CASE WHEN task_status = '6' THEN 1 ELSE 0 END) AS transfer_order_count,",
            "  SUM(CASE WHEN task_status IN ('1','6') AND actual_start_time IS NOT NULL AND actual_end_time IS NOT NULL ",
            "       THEN EXTRACT(EPOCH FROM (actual_end_time - actual_start_time))/3600 ",
            "       ELSE 0 END) AS total_inspection_hours",
            "FROM inspection_record",
            "WHERE inspection_id IS NOT NULL AND inspection_by IS NOT NULL",
            "  <if test='startTime != null and endTime != null'>",
            "    AND actual_start_time BETWEEN #{startTime} AND #{endTime}",
            "  </if>",
            "GROUP BY inspection_id",
            "ORDER BY MAX(inspection_by)",
            "</script>"
    })
    List<Map<String, Object>> selectStatsByInspector(@Param("startTime") Date startTime,
                                                     @Param("endTime") Date endTime);
}
