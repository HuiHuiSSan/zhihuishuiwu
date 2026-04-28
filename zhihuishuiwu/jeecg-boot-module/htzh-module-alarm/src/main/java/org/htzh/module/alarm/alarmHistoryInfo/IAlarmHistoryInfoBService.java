package org.htzh.module.alarm.alarmHistoryInfo;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.htzh.module.alarm.alarmHandleHistory.AlarmHandleHistory;

public interface IAlarmHistoryInfoBService {
    IPage<AlarmHistoryInfoB> getAlarmHandleHistoryPage(AlarmHistoryInfoB alarmRecord, Page<AlarmHistoryInfoB> page);
}
