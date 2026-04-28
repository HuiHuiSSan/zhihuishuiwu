package org.jeecg.modules.quartz.job;

import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.util.DateUtils;
import org.jeecg.modules.quartz.service.TaskGenerator;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 示例不带参定时任务
 * 
 * @Author Scott
 */
@Slf4j
public class SampleTaskJob implements Job {

	@Autowired
	private TaskGenerator taskGenerator;

	@Override
	public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
		taskGenerator.generateTasks();
	}
}
