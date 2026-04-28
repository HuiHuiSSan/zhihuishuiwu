package org.jeecg.modules.inspection.service;

import org.jeecg.modules.inspection.entity.InspectionTaskTemplate;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 巡检任务模版
 * @Author: jeecg-boot
 * @Date:   2025-07-14
 * @Version: V1.0
 */
public interface IInspectionTaskTemplateService extends IService<InspectionTaskTemplate> {

    /**
     * 新增巡检任务计划
     *
     * @param taskTemplate 巡检任务计划
     * @return 是否新增成功
     */
    int insertByTaks(InspectionTaskTemplate taskTemplate);

    /**
     * 修改巡检任务计划
     *
     * @param taskTemplate 巡检任务计划
     * @return 是否修改成功
     */
    int updateByTaks(InspectionTaskTemplate taskTemplate);

    /**
     * 派发指定人员
     *
     * @param taskTemplate 巡检任务计划
     * @return 是否派发成功
     */
    void distributeTask(InspectionTaskTemplate taskTemplate);

    /**
     * 日常任务下发
     */
    void generateTodayTasks();

    InspectionTaskTemplate getById(String id);
}
