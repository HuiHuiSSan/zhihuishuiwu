package org.jeecg.modules.inspection.service;

import org.jeecg.modules.quartz.service.TaskGenerator;
import org.springframework.stereotype.Service;

@Service
public class InspectionTaskGenerator implements TaskGenerator {

    private IInspectionTaskTemplateService taskTemplateService;

    @Override
    public void generateTasks() {

        taskTemplateService.generateTodayTasks();
    }
}
