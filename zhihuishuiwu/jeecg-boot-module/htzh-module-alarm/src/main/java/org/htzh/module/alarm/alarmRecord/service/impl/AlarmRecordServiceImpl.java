package org.htzh.module.alarm.alarmRecord.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang.StringUtils;
import org.htzh.common.jetlinks.common.entity.CommonRequestParam;
import org.htzh.common.jetlinks.common.entity.Term;
import org.htzh.common.jetlinks.iot.entity.rule.AlarmHandleHistoryEntity;
import org.htzh.common.jetlinks.iot.entity.rule.AlarmHandleInfo;
import org.htzh.common.jetlinks.iot.service.rule.AlarmRecordService;
import org.htzh.module.alarm.alarmRecord.entity.AlarmRecord;
import org.htzh.module.alarm.alarmRecord.service.IAlarmRecordService;
import org.htzh.module.alarm.common.State;
import org.jeecg.common.util.DateUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import static org.htzh.module.alarm.common.ParseAlarmEntity.setIfPresent;

/**
 * @Description: 告警记录
 * @Author: jeecg-boot
 * @Date: 2025-07-25
 * @Version: V1.0
 */
@Service
public class AlarmRecordServiceImpl implements IAlarmRecordService {

    @Autowired
    private AlarmRecordService alarmRecordService;


    @Override
    public IPage<AlarmRecord> getAlarmRecordPage(AlarmRecord alarmRecord, Page<AlarmRecord> page) {
        CommonRequestParam param = new CommonRequestParam();
        // 设置分页参数（当前页从0开始）
        param.setPageIndex((int) (page.getCurrent() - 1));
        // 设置分页大小（优先使用传入值，默认12）
        param.setPageSize(page.getSize() != 0 ? (int) page.getSize() : 12);

        List<Term> termList = new ArrayList<>();  // 动态存储查询条件

        // 1. 处理name条件（模糊查询）
        if (StringUtils.isNotBlank(alarmRecord.getAlarmName())) {
            termList.add(new Term(Term.Type.and, "%" + alarmRecord.getAlarmName() + "%", "like", "targetName"));
        }

        if (alarmRecord.getTargetType() != null) {
            termList.add(new Term(Term.Type.and, alarmRecord.getTargetType(), "eq", "targetType"));
        }

        // 2. 处理level条件（精确匹配）
        if (alarmRecord.getLevel() != null) {
            termList.add(new Term(Term.Type.and, alarmRecord.getLevel(), "eq", "level"));
        }
        //3.处理最近告警时间（晚于传入值）
        if(alarmRecord.getLastAlarmTime() != null){
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            termList.add(new Term(Term.Type.and,DateUtils.date2Str(alarmRecord.getLastAlarmTime(),sdf),"gt","alarmTime"));
        }

        // 4. 处理state条件（精确匹配）
        if ( alarmRecord.getStateCode() != null
                && StringUtils.isNotBlank(alarmRecord.getStateCode())) {
            termList.add(new Term(Term.Type.and, alarmRecord.getStateCode(), "eq", "state"));
        }

        // 设置查询条件（仅当有有效条件时）
        if (!termList.isEmpty()) {
            param.setTerms(termList);
        }
        JSONObject result = alarmRecordService.getList(param);

        return convertToPage(result);    
    }

    // 结果转换方法
    private Page<AlarmRecord> convertToPage(JSONObject result) {
        Page<AlarmRecord> page = new Page<>();

        if (result != null && !result.isEmpty()) {
            long total = result.getLongValue("total");
            int pageSize = result.getIntValue("pageSize");
            int pageIndex = result.getIntValue("pageIndex");

            JSONArray data = result.getJSONArray("data");
            List<AlarmRecord> records = new ArrayList<>();

            if (data != null) {
                for (int i = 0; i < data.size(); i++) {
                    JSONObject item = data.getJSONObject(i);
                    records.add(parseAlarmRecord(item));
                }
            }
            page.setTotal(total)
                    .setSize(pageSize)
                    .setCurrent(pageIndex + 1)
                    .setRecords(records);
        }

        return page;
    }


    private AlarmRecord parseAlarmRecord(JSONObject json) {
        // 使用 FastJSON2 的安全解析方式
        AlarmRecord config = new AlarmRecord();

        // 使用安全获取方法处理所有简单字段
        setIfPresent(config::setId, json, "id");
        setIfPresent(config::setUpdateBy, json, "modifierName");
        setIfPresent(config::setUpdateTime,json,"modifyTime");
        setIfPresent(config::setAlarmConfigId,json,"alarmConfigId");
        setIfPresent(config::setAlarmName,json,"alarmName");
        setIfPresent(config::setTargetType, json, "targetType");
        setIfPresent(config::setTargetId,json,"targetId");
        setIfPresent(config::setLevel, json, "level");
        setIfPresent(config::setTargetKey, json, "targetKey");
        setIfPresent(config::setTargetName, json, "targetName");
        setIfPresent(config::setSourceType, json, "sourceType");
        if(json.containsKey("alarmTime")){
            config.setAlarmTimestamp(json.getLongValue("alarmTime"));
        }
        setIfPresent(config::setSourceId, json, "sourceId");
        setIfPresent(config::setSourceName, json, "sourceName");
        setIfPresent(config::setTriggerDesc, json, "triggerDesc");
        setIfPresent(config::setActualDesc, json, "actualDesc");
        setIfPresent(config::setAlarmTime, json, "alarmTime");
        setIfPresent(config::setLastAlarmTime, json, "lastAlarmTime");
        setIfPresent(config::setHandleTime, json, "handleTime");
        setIfPresent(config::setDescription, json, "description");
        setIfPresent(config::setCreatorId, json, "creatorId");
        setIfPresent(config::setHandleType, json, "handleType");
        setIfPresent(config::setAlarmConfigSource, json, "alarmConfigSource");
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




    @Override
    public JSONObject handleAlarmRecord(AlarmHandleInfo alarmHandleInfo) {
        return alarmRecordService.handleAlarmRecord(alarmHandleInfo);
    }

    @Override
    public JSONObject getAlarmRecordHandleHistory(AlarmHandleHistoryEntity alarmHandleHistory) {
        //暂时没找到前端调用的地方，所以先传空对象;经验判定传递AlarmHandleHistoryEntity

        return alarmRecordService.getAlarmRecordHandleHistory(new CommonRequestParam());
    }

    @Override
    public JSONObject getAlarmRecordHandleHistory(String id, CommonRequestParam param) {
        //暂时没找到前端调用的地方，所以先传空对象;经验判定传递AlarmHandleHistoryEntity
        return alarmRecordService.getAlarmRecordHandleHistoryByRecordId(id,new CommonRequestParam());
    }


    @Override
    public AlarmRecord getAlarmRecordById(String id) {
        JSONObject alarmRecordById = alarmRecordService.getAlarmRecordById(id);
        AlarmRecord alarmRecord = new AlarmRecord();
        BeanUtils.copyProperties(alarmRecordById, alarmRecord);
        return alarmRecord;
    }


}
