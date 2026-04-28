package org.htzh.module.alarm.sceneLinkage.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang.StringUtils;
import org.htzh.common.jetlinks.common.entity.CommonRequestParam;
import org.htzh.common.jetlinks.common.entity.Sort;
import org.htzh.common.jetlinks.common.entity.Term;
import org.htzh.common.jetlinks.iot.entity.rule.DeviceOperation;
import org.htzh.common.jetlinks.iot.entity.rule.DeviceTrigger;
import org.htzh.common.jetlinks.iot.entity.rule.Trigger;
import org.htzh.common.jetlinks.iot.entity.scene.SceneRule;
import org.htzh.common.jetlinks.iot.executor.SelectorValue;
import org.htzh.common.jetlinks.iot.service.scene.SceneService;
import org.htzh.common.jetlinks.iot.utils.relation.VariableSource;
import org.htzh.module.alarm.common.State;
import org.htzh.module.alarm.sceneLinkage.entity.SceneLinkage;
import org.htzh.module.alarm.sceneLinkage.entity.SceneRuleAlarm;
import org.htzh.module.alarm.sceneLinkage.service.ISceneLinkageService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import static org.htzh.module.alarm.common.ParseAlarmEntity.setIfPresent;

/**
 * @Description: 场景联动
 * @Author: jeecg-boot
 * @Date: 2025-07-28
 * @Version: V1.0
 */
@Service
public class SceneLinkageServiceImpl implements ISceneLinkageService {

    @Autowired
    private SceneService sceneService;

    @Override
    public IPage<SceneLinkage> getSceneLinkagePage(SceneLinkage sceneLinkage, Page<SceneLinkage> page) {
        CommonRequestParam param = new CommonRequestParam();
        // 设置分页参数（当前页从0开始）
        param.setPageIndex((int) (page.getCurrent() - 1));
        // 设置分页大小（优先使用传入值，默认12）
        param.setPageSize(page.getSize() != 0 ? (int) page.getSize() : 12);

        List<Sort> sortList = new ArrayList<>();
        sortList.add(new Sort("createTime", "desc"));

        List<Term> termList = new ArrayList<>();  // 动态存储查询条件

        //  处理name条件（模糊查询）
        if (StringUtils.isNotBlank(sceneLinkage.getName())) {
            termList.add(new Term(Term.Type.and, "%" + sceneLinkage.getName() + "%", "like", "name"));
        }

        if (sceneLinkage.getTriggerType() != null) {
            termList.add(new Term(Term.Type.and, sceneLinkage.getTriggerType(), "eq", "targetType"));
        }

        // 3. 处理alarmId条件（分割为列表查询）
        if (StringUtils.isNotBlank(sceneLinkage.getAlarmConfigId())) {
            List<String> alarmConfigId = Arrays.asList(sceneLinkage.getAlarmConfigId().split(","));
            termList.add(new Term(Term.Type.and, alarmConfigId, "alarm-bind-rule", "id"));
        }


        //  处理state条件（精确匹配）
        if (sceneLinkage.getState() != null
                && StringUtils.isNotBlank(sceneLinkage.getState().getValue())) {
            termList.add(new Term(Term.Type.and, sceneLinkage.getState().getValue(), "eq", "state"));
        }

        // 设置查询条件（仅当有有效条件时）
        if (!termList.isEmpty()) {
            param.setTerms(termList);
        }
        param.setSorts(sortList);
        JSONObject result = sceneService.getList(param);

        return convertToPage(result);
    }

    // 结果转换方法
    private Page<SceneLinkage> convertToPage(JSONObject result) {
        Page<SceneLinkage> page = new Page<>();

        if (result != null && !result.isEmpty()) {
            long total = result.getLongValue("total");
            int pageSize = result.getIntValue("pageSize");
            int pageIndex = result.getIntValue("pageIndex");

            JSONArray data = result.getJSONArray("data");
            List<SceneLinkage> records = new ArrayList<>();

            if (data != null) {
                for (int i = 0; i < data.size(); i++) {
                    JSONObject item = data.getJSONObject(i);
                    records.add(parseSceneLinkage(item));
                }
            }
            page.setTotal(total)
                    .setSize(pageSize)
                    .setCurrent(pageIndex + 1)
                    .setRecords(records);
        }

        return page;
    }

    private SceneLinkage parseSceneLinkage(JSONObject json) {
        // 使用 FastJSON2 的安全解析方式
        SceneLinkage sence = new SceneLinkage();

        // 使用安全获取方法处理所有简单字段
        setIfPresent(sence::setId, json, "id");
        setIfPresent(sence::setUpdateBy, json, "modifierName");
        setIfPresent(sence::setUpdateTime, json, "modifyTime");
        setIfPresent(sence::setCreatorId, json, "creatorId");
        setIfPresent(sence::setCreateTime, json, "createTime");
        setIfPresent(sence::setName, json, "name");
        setIfPresent(sence::setTrigger, json, "trigger");
        setIfPresent(sence::setTriggerType, json, "triggerType");
        setIfPresent(sence::setParallel, json, "parallel");
        setIfPresent(sence::setCreatorName, json, "creatorName");
        setIfPresent(sence::setModifierId, json, "modifierId");
        setIfPresent(sence::setModifyTime, json, "modifyTime");
        setIfPresent(sence::setModifierName, json, "modifierName");
        setIfPresent(sence::setStartTime, json, "startTime");
        setIfPresent(sence::setOptions, json, "options");
        setIfPresent(sence::setBranches, json, "branches");
        setIfPresent(sence::setActions, json, "actions");
        setIfPresent(sence::setFeatures, json, "features");
        setIfPresent(sence::setTerms, json, "terms");
        setIfPresent(sence::setDescription, json, "description");

        // 单独处理 state 对象
        if (json.containsKey("state")) {
            JSONObject stateJson = json.getJSONObject("state");
            if (stateJson != null) {
                State state = new State();
                state.setText(stateJson.getString("text"));
                state.setValue(stateJson.getString("value"));
                sence.setState(state);
            }
        }

        // 单独处理 trigger --需要处理
        // 使用 Optional 处理可能为空的 trigger
        Optional.ofNullable(json.getJSONObject("trigger")).ifPresent(triggerJson -> {
            Trigger trigger = new Trigger();
            String type = triggerJson.getString("type");
            trigger.setType(type);
            trigger.setTypeName(triggerJson.getString("typeName"));

            // 使用 switch 表达式清晰处理不同类型
            switch (type) {
                case "device" -> trigger.setDevice(parseDeviceTrigger(triggerJson));
                case "timer" -> setIfPresent(trigger::setTimer, triggerJson, "timer");
                case "collector" -> setIfPresent(trigger::setCollector, triggerJson, "collector");
                default -> setIfPresent(trigger::setConfiguration, triggerJson, "configuration");
            }
            sence.setTrigger(trigger);
        });


        // 单独处理 terms --暂不处理

        // 单独处理 actions --暂不处理

        // 单独处理 branches --无需处理

        // 单独处理 features --需要处理

        return sence;
    }


    // 独立方法处理设备触发逻辑
    private DeviceTrigger parseDeviceTrigger(JSONObject triggerJson) {
        JSONObject deviceJson = triggerJson.getJSONObject("device");
        if (deviceJson == null) return null;
        DeviceTrigger deviceTrigger = new DeviceTrigger();

        deviceTrigger.setProductId(deviceJson.getString("productId"));
        deviceTrigger.setSource(VariableSource.Source.valueOf(deviceJson.getString("source")));
        deviceTrigger.setSelector(deviceJson.getString("selector"));

        // 处理设备操作
        JSONObject operationJson = deviceJson.getJSONObject("operation");
        DeviceOperation deviceOperation = new DeviceOperation();
        deviceOperation.setOperator(DeviceOperation.Operator.valueOf(operationJson.getString("operator")));
        deviceTrigger.setOperation(deviceOperation);


        List<SelectorValue> selectorValues = new ArrayList<>();
        JSONArray selectorValueJsonArray = deviceJson.getJSONArray("selectorValues");
        for (Object item : selectorValueJsonArray) {
            if (item instanceof JSONObject valueObj) {
                selectorValues.add(SelectorValue.of(
                        valueObj.getString("value"),
                        valueObj.getString("name")
                ));
            } else if (item instanceof Map<?, ?> valueMap) {
                // 处理 LinkedHashMap 情况
                selectorValues.add(SelectorValue.of(
                        valueMap.containsKey("value") ? valueMap.get("value").toString() : null,
                        valueMap.containsKey("name") ? valueMap.get("name").toString() : null
                ));
            }
        }
        deviceTrigger.setSelectorValues(selectorValues);

        return deviceTrigger;
    }


    @Override
    public JSONObject addScene(SceneRuleAlarm sceneRuleAlarm) {
        SceneRule sceneRule = new SceneRule();
        BeanUtils.copyProperties(sceneRuleAlarm, sceneRule);
        return sceneService.addScene(sceneRule);
    }

    @Override
    public JSONObject editScene(SceneRuleAlarm sceneRuleAlarm) {
        SceneRule sceneRule = new SceneRule();
        BeanUtils.copyProperties(sceneRuleAlarm, sceneRule);
        return sceneService.editScene(sceneRule);
    }

    @Override
    public JSONObject enableScene(String id) {
        JSONObject sceneById = sceneService.getSceneById(id);
        if (sceneById == null) {
            JSONObject error = new JSONObject();
            error.put("status", "500");
            error.put("message", "未找到对应数据");
            return error;
        }
        if (sceneById.getJSONArray("branches") == null) {
            JSONObject error = new JSONObject();
            error.put("status", "500");
            error.put("message", "未配置条件的规则不能启用");
            return error;
        }
        return sceneService.enableScene(id);
    }

    @Override
    public JSONObject disableScene(String id) {
        JSONObject sceneById = sceneService.getSceneById(id);
        if (sceneById == null) {
            JSONObject error = new JSONObject();
            error.put("status", "500");
            error.put("message", "未找到对应数据");
            return error;
        }
        return sceneService.disableScene(id);
    }

    @Override
    public JSONObject delScene(String id) {
        JSONObject sceneById = sceneService.getSceneById(id);
        if (sceneById == null) {
            JSONObject error = new JSONObject();
            error.put("status", "500");
            error.put("message", "未找到对应数据");
            return error;
        }
        if (!sceneById.getJSONObject("state").getString("value").equals("disable")) {
            JSONObject error = new JSONObject();
            error.put("status", "500");
            error.put("message", "请先禁用场景");
            return error;
        }
        return sceneService.delScene(id);
    }

    @Override
    public SceneLinkage getSceneById(String id) {
        JSONObject sceneById = sceneService.getSceneById(id);
//        SceneLinkage sceneLinkage = parseSceneLinkage(sceneById);
        SceneLinkage sceneLinkage = JSONObject.toJavaObject(sceneById, SceneLinkage.class);
        return sceneLinkage;
    }




}
