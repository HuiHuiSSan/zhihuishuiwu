package org.htzh.module.alarm.alarmHandleHistory;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

public interface IAlarmHandleHistoryService {
    IPage<AlarmHandleHistory> getAlarmHandleHistoryPage(AlarmHandleHistory alarmRecord, Page<AlarmHandleHistory> page);
}
