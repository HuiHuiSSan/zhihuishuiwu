package org.htzh.module.alarm.alarmRecord.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.htzh.common.jetlinks.common.entity.CommonRequestParam;
import org.htzh.common.jetlinks.iot.entity.rule.AlarmHandleHistoryEntity;
import org.htzh.common.jetlinks.iot.entity.rule.AlarmHandleInfo;
import org.htzh.module.alarm.alarmRecord.entity.AlarmRecord;

/**
 * @Description: 告警记录
 * @Author: jeecg-boot
 * @Date:   2025-07-25
 * @Version: V1.0
 */
public interface IAlarmRecordService {

    IPage<AlarmRecord> getAlarmRecordPage(AlarmRecord alarmRecord, Page<AlarmRecord> page);


    JSONObject handleAlarmRecord(AlarmHandleInfo alarmHandleInfo);

    JSONObject getAlarmRecordHandleHistory(AlarmHandleHistoryEntity alarmHandleHistory);

    JSONObject getAlarmRecordHandleHistory(String id, CommonRequestParam param);

    AlarmRecord getAlarmRecordById(String id);

}
