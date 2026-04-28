package org.htzh.module.alarm.alarmConfig.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.htzh.common.jetlinks.iot.entity.rule.AlarmRuleBindEntity;
import org.htzh.module.alarm.alarmConfig.entity.AlarmConfig;

/**
 * @Description: 报警配置
 * @Author: jeecg-boot
 * @Date: 2025-07-23
 * @Version: V1.0
 */
public interface IAlarmConfigService {

    IPage<AlarmConfig> getAlarmConfigPage(AlarmConfig alarmConfig, Page<AlarmConfig> page);

    IPage<AlarmConfig> getAlarmConfigUnScenePage(AlarmRuleBindEntity alarmRuleBind, Page<AlarmConfig> page);

    JSONObject addAlarmConfig(AlarmConfig alarmConfig);

    JSONObject editAlarmConfig(AlarmConfig alarmConfig);

    String delBatchAlarmConfig(String ids);

    JSONObject delAlarmConfig(String id);

    AlarmConfig getAlarmConfigById(String id);
}
