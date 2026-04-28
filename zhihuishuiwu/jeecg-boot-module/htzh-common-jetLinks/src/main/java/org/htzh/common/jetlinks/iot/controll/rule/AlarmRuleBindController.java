package org.htzh.common.jetlinks.iot.controll.rule;

import com.alibaba.fastjson.JSONObject;
import org.htzh.common.jetlinks.common.BaseController;
import org.htzh.common.jetlinks.common.BaseService;
import org.htzh.common.jetlinks.common.entity.CommonRequestParam;
import org.htzh.common.jetlinks.iot.entity.rule.AlarmRuleBindEntity;
import org.htzh.common.jetlinks.iot.service.rule.AlarmRuleBindService;
import org.jeecg.common.api.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/iot/alarm/rule/bind")
public class AlarmRuleBindController extends BaseController<CommonRequestParam> {

    @Autowired
    private AlarmRuleBindService alarmRuleBindService;

    //保存数据
    @PostMapping("/bindPatch")
    public Result<JSONObject> bindPatch(@RequestBody List<AlarmRuleBindEntity> alarmRuleBindEntityList) {
        return Result.OK(alarmRuleBindService.bindPatch(alarmRuleBindEntityList));
    }

    //删除指定分支的告警规则绑定
    @PostMapping("/delBindByAlarmIAndRuleId")
    public Result<JSONObject> delBindByAlarmIAndRuleId(@RequestBody AlarmRuleBindEntity alarmRuleBindEntity) {
        // 使用作为请求体
        return Result.ok(alarmRuleBindService.delBindByAlarmIAndRuleId(alarmRuleBindEntity.getAlarmId(),alarmRuleBindEntity.getRuleId(),alarmRuleBindEntity.getBranchIndexes()));

    }





    @Override
    protected BaseService getService() {
        return alarmRuleBindService;
    }
}
