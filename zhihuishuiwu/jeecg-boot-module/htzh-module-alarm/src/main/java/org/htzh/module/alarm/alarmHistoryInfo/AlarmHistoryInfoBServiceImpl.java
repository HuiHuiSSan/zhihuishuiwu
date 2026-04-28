package org.htzh.module.alarm.alarmHistoryInfo;


import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.htzh.common.jetlinks.common.entity.CommonRequestParam;
import org.htzh.common.jetlinks.common.entity.Term;
import org.htzh.common.jetlinks.iot.service.rule.AlarmRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

import static org.htzh.module.alarm.common.ParseAlarmEntity.setIfPresent;

@Service
public class AlarmHistoryInfoBServiceImpl implements IAlarmHistoryInfoBService {

    @Autowired
    private AlarmRecordService alarmRecordService;

    @Override
    public IPage<AlarmHistoryInfoB> getAlarmHandleHistoryPage(AlarmHistoryInfoB alarmRecord, Page<AlarmHistoryInfoB> page) {
        CommonRequestParam param = new CommonRequestParam();
        // 设置分页参数（当前页从0开始）
        param.setPageIndex((int) (page.getCurrent() - 1));
        // 设置分页大小（优先使用传入值，默认12）
        param.setPageSize(page.getSize() != 0 ? (int) page.getSize() : 12);

        List<Term> termList = new ArrayList<>();  // 动态存储查询条件

        //alarmTime
        if(alarmRecord.getAlarmTime() != null){
            termList.add(new Term(Term.Type.and, alarmRecord.getAlarmTime(), "gt", "alarmTime"));
        }

        //告警源
        if (alarmRecord.getSourceName() != null) {
            termList.add(new Term(Term.Type.and, "%"+alarmRecord.getSourceName()+"%", "like", "sourceName"));
        }

        if (alarmRecord.getActualDesc() != null) {
            termList.add(new Term(Term.Type.and, "%"+alarmRecord.getActualDesc()+"%", "like", "actualDesc"));
        }


        // 设置查询条件（仅当有有效条件时）
        if (!termList.isEmpty()) {
            param.setTerms(termList);
        }
        JSONObject result = alarmRecordService.getAlarmRecordHistoryByRecordId(alarmRecord.getAlarmRecordId(), param);

        return convertToPage(result);
    }

    private Page<AlarmHistoryInfoB> convertToPage(JSONObject result) {
        Page<AlarmHistoryInfoB> page = new Page<>();

        if (result != null && !result.isEmpty()) {
            long total = result.getLongValue("total");
            int pageSize = result.getIntValue("pageSize");
            int pageIndex = result.getIntValue("pageIndex");

            JSONArray data = result.getJSONArray("data");
            List<AlarmHistoryInfoB> records = new ArrayList<>();

            if (data != null) {
                for (int i = 0; i < data.size(); i++) {
                    JSONObject item = data.getJSONObject(i);
                    records.add(parseAlarmHistoryInfoB(item));
                }
            }
            page.setTotal(total)
                    .setSize(pageSize)
                    .setCurrent(pageIndex + 1)
                    .setRecords(records);
        }

        return page;
    }

    private AlarmHistoryInfoB parseAlarmHistoryInfoB(JSONObject json) {
        // 使用 FastJSON2 的安全解析方式
        AlarmHistoryInfoB config = new AlarmHistoryInfoB();

        // 使用安全获取方法处理所有简单字段
        setIfPresent(config::setId, json, "id");
        setIfPresent(config::setAlarmConfigId, json, "alarmConfigId");
        setIfPresent(config::setAlarmConfigName, json, "alarmConfigName");
        setIfPresent(config::setAlarmRecordId, json, "alarmRecordId");
        setIfPresent(config::setLevel, json, "level");
        setIfPresent(config::setDescription, json, "description");
        setIfPresent(config::setAlarmTime, json, "alarmTime");
        setIfPresent(config::setTargetType, json, "targetType");
        setIfPresent(config::setTargetName, json, "targetName");
        setIfPresent(config::setTargetId, json, "targetId");
        setIfPresent(config::setSourceType, json, "sourceType");
        setIfPresent(config::setSourceId, json, "sourceId");
        setIfPresent(config::setSourceName, json, "sourceName");
        setIfPresent(config::setBindings, json, "bindings");
        setIfPresent(config::setAlarmInfo, json, "alarmInfo");
        setIfPresent(config::setTermSpec, json, "termSpec");
        setIfPresent(config::setAlarmConfigSource, json, "alarmConfigSource");
        setIfPresent(config::setTriggerDesc, json, "triggerDesc");
        setIfPresent(config::setActualDesc, json, "actualDesc");
        setIfPresent(config::setCreatorId, json, "creatorId");



        // 单独处理 termSpec --暂不处理



        return config;
    }


}
