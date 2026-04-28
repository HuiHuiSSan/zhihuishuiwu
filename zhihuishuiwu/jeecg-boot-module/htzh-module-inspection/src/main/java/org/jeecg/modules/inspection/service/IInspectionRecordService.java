package org.jeecg.modules.inspection.service;

import org.jeecg.modules.inspection.entity.InspectionRecord;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.inspection.entity.InspectionTaskTemplate;

/**
 * @Description: 巡检记录
 * @Author: jeecg-boot
 * @Date:   2025-07-15
 * @Version: V1.0
 */
public interface IInspectionRecordService extends IService<InspectionRecord> {

    /**
     * 开始巡检
     *
     * @param inspectionRecord 开始巡检
     * @return 开始巡检
     */
    int startInspection(InspectionRecord inspectionRecord);

    /**
     * 结束巡检
     *
     * @param inspectionRecord 结束巡检
     * @return 结束巡检
     */
    int endInspection(InspectionRecord inspectionRecord);

    /**
     * 转维修工单
     *
     * @param record 巡检任务
     * @return 是否成功转维修
     */
    int transferRepair(InspectionRecord record);

    //运营驾驶舱---巡检完成率
    InspectionRecord getInspectionStats();
}
