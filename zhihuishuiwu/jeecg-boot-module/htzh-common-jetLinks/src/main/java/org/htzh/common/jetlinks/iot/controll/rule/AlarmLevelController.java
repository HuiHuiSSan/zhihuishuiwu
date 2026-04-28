package org.htzh.common.jetlinks.iot.controll.rule;

import com.alibaba.fastjson.JSONObject;
import org.htzh.common.jetlinks.iot.entity.rule.AlarmLevelInfo;
import org.htzh.common.jetlinks.iot.service.rule.AlarmLevelService;
import org.jeecg.common.api.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/iot/alarm/level")
public class AlarmLevelController {

    @Autowired
    private AlarmLevelService alarmLevelService;

    //获取默认告警级别
    @GetMapping("/getDefaultAlarmLevel")
    public Result<JSONObject> getDefaultAlarmLevel() {
        return Result.OK(alarmLevelService.getDefaultAlarmLevel());
    }

    //修改默认告警级别
    @PostMapping("/editDefaultAlarmLevel")
    public Result<JSONObject> editDefaultAlarmLevel(@RequestBody List<AlarmLevelInfo> jsonArray) {
        return Result.OK(alarmLevelService.editDefaultAlarmLevel(jsonArray));
    }

}
