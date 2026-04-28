package org.htzh.common.jetlinks.iot.controll.scene;

import com.alibaba.fastjson.JSONArray;
import org.htzh.common.jetlinks.iot.entity.scene.SceneRule;
import org.htzh.common.jetlinks.iot.service.scene.SceneService;
import org.jeecg.common.api.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/iot/scene")
public class SceneController {

    @Autowired
    private SceneService sceneService;

    //获取支持的触发器类型
    @GetMapping("/getTriggerSupports")
    public Result<JSONArray> getDefaultAlarmLevel() {
        return Result.OK(sceneService.getTriggerSupports());
    }

    //获取支持的设备选择器
    @GetMapping("/getDeviceSelectors")
    public Result<JSONArray> getDeviceSelectors() {
        return Result.OK(sceneService.getDeviceSelectors());
    }

    //获取支持的聚合函数
    @GetMapping("/getAggregationSupports")
    public Result<JSONArray> getAggregationSupports() {
        return Result.OK(sceneService.getAggregationSupports());
    }

    //获取支持的动作类型
    @GetMapping("/getActionSupports")
    public Result<JSONArray> getActionSupports() {
        return Result.OK(sceneService.getDeviceSelectors());
    }

    //解析规则中输出的变量
    @PostMapping("/parseVariables")
    public Result<JSONArray> parseVariables(@RequestBody SceneRule sceneRule) {
        return Result.OK(sceneService.parseVariables(sceneRule));
    }

    //根据触发器解析出支持的条件列
    @PostMapping("/getTermColumn")
    public Result<JSONArray> getTermColumn(@RequestBody SceneRule sceneRule) {
        return Result.OK(sceneService.getTermColumn(sceneRule));
    }

    //解析数组需要的子元素支持的条件列
    @PostMapping("/getChildTermColumn")
    public Result<JSONArray> getChildTermColumn(@RequestBody SceneRule sceneRule) {
        return Result.OK(sceneService.getChildTermColumn(sceneRule));
    }

}