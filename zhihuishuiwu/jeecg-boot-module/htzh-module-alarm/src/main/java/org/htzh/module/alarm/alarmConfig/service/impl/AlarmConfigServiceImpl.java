package org.htzh.module.alarm.alarmConfig.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang.StringUtils;
import org.htzh.common.jetlinks.common.constants.TermType;
import org.htzh.common.jetlinks.common.entity.CommonRequestParam;
import org.htzh.common.jetlinks.common.entity.Term;
import org.htzh.common.jetlinks.iot.entity.rule.AlarmConfigDetail;
import org.htzh.common.jetlinks.iot.entity.rule.AlarmConfigEntity;
import org.htzh.common.jetlinks.iot.entity.rule.AlarmRuleBindEntity;
import org.htzh.common.jetlinks.iot.enums.rule.AlarmState;
import org.htzh.common.jetlinks.iot.service.rule.AlarmConfigService;
import org.htzh.module.alarm.alarmConfig.entity.AlarmConfig;
import org.htzh.module.alarm.alarmConfig.service.IAlarmConfigService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.htzh.module.alarm.common.ParseAlarmEntity.setIfPresent;


/**
 * @Description: 报警配置
 * @Author: jeecg-boot
 * @Date: 2025-07-23
 * @Version: V1.0
 */
@Service
public class AlarmConfigServiceImpl implements IAlarmConfigService {

    @Autowired
    private AlarmConfigService alarmConfigService;


    @Override
    public IPage<AlarmConfig> getAlarmConfigPage(AlarmConfig alarmConfig, Page<AlarmConfig> page) {
        CommonRequestParam param = new CommonRequestParam();
        // 设置分页参数（当前页从0开始）
        param.setPageIndex((int) (page.getCurrent() - 1));
        // 设置分页大小（优先使用传入值，默认12）
        param.setPageSize(page.getSize() != 0 ? (int) page.getSize() : 12);

        List<Term> termList = new ArrayList<>();  // 动态存储查询条件

        // 1. 处理name条件（模糊查询）
        if (StringUtils.isNotBlank(alarmConfig.getName())) {
            termList.add(new Term(Term.Type.and, "%" + alarmConfig.getName() + "%", "like", "name"));
        }

        if (alarmConfig.getTargetType() != null) {
            termList.add(new Term(Term.Type.and, alarmConfig.getTargetType(), "eq", "targetType"));
        }

        // 2. 处理level条件（精确匹配）
        if (alarmConfig.getLevels() != null) {
            termList.add(new Term(Term.Type.and, alarmConfig.getLevels(), "in", "level"));
        }

        // 3. 处理sceneId条件（分割为列表查询）
        if (StringUtils.isNotBlank(alarmConfig.getSceneId())) {
            // 获取alarmConfig.getSceneId()，根据逗号切割，对得到的数组每一个非空的值，都做一遍termList.add(new Term(Term.Type.and, data, "rule-bind-alarm", "id"));
            String[] sceneIds = alarmConfig.getSceneId().split(",");
            for (String sceneId : sceneIds) {
                if (StringUtils.isNotBlank(sceneId)) {
                    termList.add(new Term(Term.Type.or, sceneId.trim(), "rule-bind-alarm", "id"));
                }
            }
        }

        // 4. 处理state条件（精确匹配）
        if ( alarmConfig.getState() != null
                && StringUtils.isNotBlank(alarmConfig.getState().getValue())) {
            termList.add(new Term(Term.Type.and, alarmConfig.getState().getValue(), "eq", "state"));
        }

        // 设置查询条件（仅当有有效条件时）
        if (!termList.isEmpty()) {
            param.setTerms(termList);
        }
        JSONObject result = alarmConfigService.queryAlarmConfigDetail(param);

        return convertToPage(result);
    }

    public IPage<AlarmConfig> getAlarmConfigUnScenePage(AlarmRuleBindEntity alarmRuleBind, Page<AlarmConfig> page) {
        CommonRequestParam param = new CommonRequestParam();
        // 设置分页参数（当前页从0开始）
        param.setPageIndex((int) (page.getCurrent() - 1));
        // 设置分页大小（优先使用传入值，默认12）
        param.setPageSize(page.getSize() != 0 ? (int) page.getSize() : 12);

        List<Term> termList = new ArrayList<>();  // 动态存储查询条件

        if (alarmRuleBind.getBranchIndex() != null && alarmRuleBind.getRuleId() != null){
            termList.add(new Term( null , alarmRuleBind.getRuleId() + ":" +alarmRuleBind.getBranchIndex(), "rule-bind-alarm$not", "id"));
            termList.add(new Term(Term.Type.and, alarmRuleBind.getRuleId() + ":" +AlarmRuleBindEntity.ANY_BRANCH_INDEX, "rule-bind-alarm$not", "branchIndex"));
            termList.add(new Term(Term.Type.and, "collector", "neq", "targetType"));
        }

        // 设置查询条件（仅当有有效条件时）
        if (!termList.isEmpty()) {
            param.setTerms(termList);
        }
        JSONObject result = alarmConfigService.queryAlarmConfigDetail(param);

        return convertToPage(result);

    }

    // 结果转换方法
    private Page<AlarmConfig> convertToPage(JSONObject result) {
        Page<AlarmConfig> page = new Page<>();

        if (result != null && !result.isEmpty()) {
            long total = result.getLongValue("total");
            int pageSize = result.getIntValue("pageSize");
            int pageIndex = result.getIntValue("pageIndex");

            JSONArray data = result.getJSONArray("data");
            List<AlarmConfig> records = new ArrayList<>();

            if (data != null) {
                for (int i = 0; i < data.size(); i++) {
                    JSONObject item = data.getJSONObject(i);
                    records.add(parseAlarmConfig(item));
                }
            }
            page.setTotal(total)
                    .setSize(pageSize)
                    .setCurrent(pageIndex + 1)
                    .setRecords(records);
        }

        return page;
    }

    @Override
    public JSONObject addAlarmConfig(AlarmConfig alarmConfig) {
        AlarmConfigEntity alarmConfigEntity = new AlarmConfigEntity();
        BeanUtils.copyProperties(alarmConfig, alarmConfigEntity);
//        //单独处理state
//        if(alarmConfig.getState() != null
//                && StringUtils.isNotBlank(alarmConfig.getState().getValue())){
//            alarmConfigEntity.setState(alarmConfig.getState().getValue());
//
//        }

        return alarmConfigService.addAlarmConfig(alarmConfigEntity);
    }

    @Override
    public JSONObject editAlarmConfig(AlarmConfig alarmConfig) {
        AlarmConfigEntity alarmConfigEntity = new AlarmConfigEntity();
        BeanUtils.copyProperties(alarmConfig, alarmConfigEntity);
        //单独处理state
        // 手动转换state属性
        if (alarmConfig.getState() != null &&
                StringUtils.isNotBlank(alarmConfig.getState().getValue())) {
            alarmConfigEntity.setState(AlarmState.valueOf(alarmConfig.getState().getValue()));
        }
        return alarmConfigService.editAlarmConfig(alarmConfigEntity);
    }


    @Override
    public String delBatchAlarmConfig(String ids) {
        // 处理空输入
        if (ids == null || ids.trim().isEmpty()) {
            return "删除失败：未提供有效的ID列表";
        }

        String[] idArray = ids.split(",");
        int total = idArray.length;
        int successCount = 0;
        List<String> failureDetails = new ArrayList<>();

        for (String id : idArray) {
            JSONObject result = alarmConfigService.delAlarmConfig(id.trim());
            Integer status = result.getInteger("status");

            if (status != null && status == 0) {
                successCount++;
            } else {
                // 构建失败详情
                String name = result.getString("name");
                String message = result.getString("message");
                String detail = String.format("ID:%s, 名称:%s, 原因:%s",
                        id,
                        name != null ? name : "N/A",
                        message != null ? message : "未知错误");
                failureDetails.add(detail);
            }
        }

        // 构建结果信息
        if (failureDetails.isEmpty()) {
            return String.format("成功删除%d条数据", total);
        } else {
            StringBuilder resultMsg = new StringBuilder();
            resultMsg.append(String.format("成功删除%d条，失败%d条。失败详情：", successCount, failureDetails.size()));
            resultMsg.append(String.join("; ", failureDetails));
            return resultMsg.toString();
        }
    }

    @Override
    public JSONObject delAlarmConfig(String id) {
        return alarmConfigService.delAlarmConfig(id);
    }

    @Override
    public AlarmConfig getAlarmConfigById(String id) {
        JSONObject alarmConfigById = alarmConfigService.getAlarmConfigById(id);
        AlarmConfig alarmConfig = new AlarmConfig();
        BeanUtils.copyProperties(alarmConfigById, alarmConfig);
        return alarmConfig;
    }


    private AlarmConfig parseAlarmConfig(JSONObject json) {
        // 使用 FastJSON2 的安全解析方式
        AlarmConfig config = new AlarmConfig();

        // 使用安全获取方法处理所有简单字段
        setIfPresent(config::setId, json, "id");
        setIfPresent(config::setName, json, "name");
        setIfPresent(config::setTargetType, json, "targetType");
        setIfPresent(config::setLevel, json, "level");
        setIfPresent(config::setSceneTriggerType, json, "sceneTriggerType");
        setIfPresent(config::setDescription, json, "description");
        setIfPresent(config::setCreatorId, json, "creatorId");
        setIfPresent(config::setCreatorName, json, "creatorName");
        setIfPresent(config::setModifierid, json, "modifierId");
        setIfPresent(config::setCreateTime, json, "createTime");
        setIfPresent(config::setModifyTime, json, "modifyTime");

        // 单独处理 state 对象
        if (json.containsKey("state")) {
            JSONObject stateJson = json.getJSONObject("state");
            if (stateJson != null) {
                AlarmConfig.AlarmState state = new AlarmConfig.AlarmState();
                state.setText(stateJson.getString("text"));
                state.setValue(stateJson.getString("value"));
                config.setState(state);
            }
        }

        // 单独处理 scene 数组
        config.setScene(parseSceneArray(json.getJSONArray("scene")));

        return config;
    }



    // 处理 scene 数组
    private List<AlarmConfigDetail.SceneInfo> parseSceneArray(JSONArray sceneArray) {
        if (sceneArray == null || sceneArray.isEmpty()) {
            return Collections.emptyList();
        }

        List<AlarmConfigDetail.SceneInfo> sceneList = new ArrayList<>(sceneArray.size());
        for (int i = 0; i < sceneArray.size(); i++) {
            JSONObject sceneJson = sceneArray.getJSONObject(i);
            if (sceneJson != null) {
                sceneList.add(parseSceneInfo(sceneJson));
            }
        }
        return sceneList;
    }


    private AlarmConfigDetail.SceneInfo parseSceneInfo(JSONObject sceneJson) {
        AlarmConfigDetail.SceneInfo scene = new AlarmConfigDetail.SceneInfo();
        scene.setId(sceneJson.getString("id"));
        scene.setName(sceneJson.getString("name"));
        scene.setTriggerType(sceneJson.getString("triggerType"));

        // 解析 state 字段
        JSONObject stateJson = sceneJson.getJSONObject("state");
        if (stateJson != null) {
            AlarmConfigDetail.SceneInfo.RIState riState = new AlarmConfigDetail.SceneInfo.RIState();
            riState.setText(stateJson.getString("text"));
            riState.setValue(stateJson.getString("value"));
            scene.setState(riState);
        }
        return scene;
    }
}
