package org.htzh.common.jetlinks.iot.service.rule;

import com.alibaba.fastjson.JSONObject;
import org.apache.poi.ss.formula.functions.T;
import org.htzh.common.jetlinks.common.BaseService;
import org.htzh.common.jetlinks.common.entity.CommonRequestParam;
import org.htzh.common.jetlinks.iot.entity.rule.AlarmRuleBindEntity;
import org.htzh.common.jetlinks.utils.JetLinksHttpUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlarmRuleBindService extends BaseService<CommonRequestParam> {


    private static final String BASE_URL = "/alarm/rule/bind";

    @Autowired
    protected JetLinksHttpUtil httpUtil;


    /**
     *保存数据
     */
    public JSONObject bindPatch(List<AlarmRuleBindEntity> alarmRuleBindEntityList) {
        // 使用空JSONObject作为请求体
        JSONObject response = httpUtil.patchRequest(BASE_URL, alarmRuleBindEntityList);
        return response.getJSONObject("result");
    }

    /**
     * 根据ID查询
     */
    public JSONObject getBindById(String id) {
        // 使用作为请求体
        JSONObject response = httpUtil.getRequest(BASE_URL + "/"+id, null);
        return response.getJSONObject("result");
    }

    /**
     * 根据ID修改数据
     */
    public JSONObject editBindById(AlarmRuleBindEntity alarmRuleBindEntity) {
        // 使用作为请求体
        JSONObject response = httpUtil.putRequest(BASE_URL + "/"+alarmRuleBindEntity.getId(), alarmRuleBindEntity);
        return response.getJSONObject("result");
    }

    /**
     * 根据ID删除
     */
    public JSONObject delBindById(String id) {
        // 使用作为请求体
        JSONObject response = httpUtil.deleteRequest(BASE_URL + "/"+id);
        return response.getJSONObject("result");
    }


    /**
     * 删除指定分支的告警规则绑定
     */
    public JSONObject delBindByAlarmIAndRuleId(String alarmId, String ruleId, List<Integer> branchIndex) {
        // 使用作为请求体
        JSONObject response = httpUtil.postRequest(BASE_URL + "/"+alarmId+"/"+ruleId+"/_delete", (List) branchIndex);
        return response.getJSONObject("result");
    }

    @Override
    protected String getEndpoint() {
        return BASE_URL+QUERY;
    }

}
