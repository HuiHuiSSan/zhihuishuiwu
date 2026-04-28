package org.htzh.common.jetlinks.iot.controll.rule;

import com.alibaba.fastjson.JSONArray;
import org.htzh.common.jetlinks.common.BaseController;
import org.htzh.common.jetlinks.common.BaseService;
import org.htzh.common.jetlinks.common.entity.CommonRequestParam;
import org.htzh.common.jetlinks.iot.service.rule.AlarmConfigService;
import org.jeecg.common.api.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/iot/alarm/config")
public class AlarmConfigController extends BaseController<CommonRequestParam> {

    @Autowired
    private AlarmConfigService alarmConfigService;

    //获取支持的告警目标类型
    @GetMapping("/getAlarmTargetType")
    public Result<JSONArray> getDefaultAlarmLevel() {
        return Result.OK(alarmConfigService.getAlarmTargetType());
    }


    @Override
    protected BaseService getService() {
        return alarmConfigService;
    }
}
