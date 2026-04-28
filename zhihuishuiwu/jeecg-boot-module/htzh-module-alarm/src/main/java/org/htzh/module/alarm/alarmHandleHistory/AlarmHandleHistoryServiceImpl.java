package org.htzh.module.alarm.alarmHandleHistory;


import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang.StringUtils;
import org.htzh.common.jetlinks.common.entity.CommonRequestParam;
import org.htzh.common.jetlinks.common.entity.Sort;
import org.htzh.common.jetlinks.common.entity.Term;
import org.htzh.common.jetlinks.iot.service.rule.AlarmRecordService;
import org.htzh.module.alarm.common.State;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

import static org.htzh.module.alarm.common.ParseAlarmEntity.setIfPresent;

@Service
public class AlarmHandleHistoryServiceImpl implements IAlarmHandleHistoryService {

    @Autowired
    private AlarmRecordService alarmRecordService;

    @Override
    public IPage<AlarmHandleHistory> getAlarmHandleHistoryPage(AlarmHandleHistory alarmRecord, Page<AlarmHandleHistory> page) {
        CommonRequestParam param = new CommonRequestParam();
        // 设置分页参数（当前页从0开始）
        param.setPageIndex((int) (page.getCurrent() - 1));
        // 设置分页大小（优先使用传入值，默认12）
        param.setPageSize(page.getSize() != 0 ? (int) page.getSize() : 12);

        List<Term> termList = new ArrayList<>();  // 动态存储查询条件

        //handleTime
        if(alarmRecord.getHandleTime() != null){
            termList.add(new Term(Term.Type.and, alarmRecord.getHandleTime(), "gt", "handleTime"));

        }

        //alarmTime
        if(alarmRecord.getAlarmTime() != null){
            termList.add(new Term(Term.Type.and, alarmRecord.getAlarmTime(), "gt", "alarmTime"));
        }

        //处理结果
        if (alarmRecord.getDescription() != null) {
            termList.add(new Term(Term.Type.and, "%"+alarmRecord.getDescription()+"%", "like", "description"));
        }

        //处理类型（精确匹配）
        if (alarmRecord.getHandleType() != null) {
            termList.add(new Term(Term.Type.and, alarmRecord.getHandleType(), "eq", "handleType"));
        }

        // 4. 处理state条件（精确匹配）
        if (alarmRecord.getState() != null
                && StringUtils.isNotBlank(alarmRecord.getState().getValue())) {
            termList.add(new Term(Term.Type.and, alarmRecord.getState().getValue(), "eq", "state"));
        }

        // 设置查询条件（仅当有有效条件时）
        if (!termList.isEmpty()) {
            param.setTerms(termList);
        }


        //增加排序
        Sort sort = new Sort();
        sort.setName("createTime");
        sort.setOrder("desc");
        List<Sort> sortList = new ArrayList<>();
        sortList.add(sort);
        param.setSorts(sortList);
        JSONObject result = alarmRecordService.getAlarmRecordHandleHistoryByRecordId(alarmRecord.getAlarmRecordId(), param);

        return convertToPage(result);
    }

    private Page<AlarmHandleHistory> convertToPage(JSONObject result) {
        Page<AlarmHandleHistory> page = new Page<>();

        if (result != null && !result.isEmpty()) {
            long total = result.getLongValue("total");
            int pageSize = result.getIntValue("pageSize");
            int pageIndex = result.getIntValue("pageIndex");

            JSONArray data = result.getJSONArray("data");
            List<AlarmHandleHistory> records = new ArrayList<>();

            if (data != null) {
                for (int i = 0; i < data.size(); i++) {
                    JSONObject item = data.getJSONObject(i);
                    records.add(parseAlarmHandleHistory(item));
                }
            }
            page.setTotal(total)
                    .setSize(pageSize)
                    .setCurrent(pageIndex + 1)
                    .setRecords(records);
        }

        return page;
    }

    private AlarmHandleHistory parseAlarmHandleHistory(JSONObject json) {
        // 使用 FastJSON2 的安全解析方式
        AlarmHandleHistory config = new AlarmHandleHistory();

        // 使用安全获取方法处理所有简单字段
        setIfPresent(config::setId, json, "id");
        setIfPresent(config::setAlarmId, json, "alarmId");
        setIfPresent(config::setAlarmRecordId, json, "alarmRecordId");
        setIfPresent(config::setHandleType, json, "handleType");
        setIfPresent(config::setDescription, json, "description");
        setIfPresent(config::setHandleTime, json, "handleTime");
        setIfPresent(config::setTargetId, json, "targetId");
        setIfPresent(config::setAlarmTime, json, "alarmTime");
        setIfPresent(config::setTargetType, json, "targetType");
        setIfPresent(config::setTargetName, json, "targetName");
        setIfPresent(config::setSourceType, json, "sourceType");
        setIfPresent(config::setSourceId, json, "sourceId");
        setIfPresent(config::setSourceName, json, "sourceName");
        setIfPresent(config::setLevel, json, "level");
        setIfPresent(config::setTriggerDesc, json, "triggerDesc");
        setIfPresent(config::setActualDesc, json, "actualDesc");
        setIfPresent(config::setSerialNumber, json, "serialNumber");
        setIfPresent(config::setCreatorId, json, "creatorId");
        setIfPresent(config::setCreateTime, json, "createTime");

        // 单独处理 state 对象
        if (json.containsKey("state")) {
            JSONObject stateJson = json.getJSONObject("state");
            if (stateJson != null) {
                State state = new State();
                state.setText(stateJson.getString("text"));
                state.setValue(stateJson.getString("value"));
                config.setState(state);
            }
        }

        // 单独处理 termSpec --暂不处理

        return config;
    }


}
