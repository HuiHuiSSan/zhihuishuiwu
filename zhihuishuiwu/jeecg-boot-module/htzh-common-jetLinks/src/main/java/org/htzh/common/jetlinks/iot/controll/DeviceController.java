package org.htzh.common.jetlinks.iot.controll;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.htzh.common.jetlinks.common.BaseController;
import org.htzh.common.jetlinks.common.BaseService;
import org.htzh.common.jetlinks.common.entity.CommonAggRequest;
import org.htzh.common.jetlinks.common.entity.CommonRequestParam;
import org.htzh.common.jetlinks.iot.service.DeviceService;
import org.jeecg.common.api.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/iot/device")
public class DeviceController extends BaseController<CommonRequestParam> {

    @Autowired
    private DeviceService deviceService;

    /**
     * 获取指定ID设备详情
     * @return
     */
    @GetMapping("/getDeviceDetailById")
    public Result<JSONObject> getDeviceDetailById(String id) {
        return Result.OK(deviceService.getDeviceDetailById(id));
    }

    /**
     * 获取指定设备的最新属性值，为空默认全查
     * @return
     */
    @GetMapping("/getPropertiesById")
    public Result<JSONArray> getPropertiesById(@RequestParam String deviceId, @RequestParam String[] properties) {
        return Result.OK(deviceService.getPropertiesById(deviceId, properties));
    }


    /**
     * 获取指定设备指定属性的历史属性值列表
     * @return
     */
    @PostMapping("/getPropertyHisById")
    public Result<JSONObject> getPropertyHisById(@RequestParam String deviceId, @RequestParam String property, @RequestBody CommonRequestParam param) {
        return Result.OK(deviceService.getPropertyHisById(deviceId, property, param));
    }

    /**
     * 获取指定属性的聚合值
     * @return
     */
    @PostMapping("/getAggPropertiesById")
    public Result<JSONArray> getAggPropertiesById(@RequestParam String deviceId, @RequestBody CommonAggRequest aggRequest) {
        return Result.OK(deviceService.getAggPropertiesById(deviceId, aggRequest));
    }


    @Override
    protected BaseService getService() {
        return deviceService;
    }
}