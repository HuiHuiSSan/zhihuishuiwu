package org.htzh.common.jetlinks.iot.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.htzh.common.jetlinks.common.BaseService;
import org.htzh.common.jetlinks.common.entity.CommonAggRequest;
import org.htzh.common.jetlinks.common.entity.CommonRequestParam;
import org.springframework.stereotype.Service;

@Service
public class DeviceService extends BaseService<CommonRequestParam> {

    private static final String  BASE_URL ="/device/instance";

    /**
     * 获取指定ID设备详情
     * @return
     */
    public JSONObject getDeviceDetailById(String id) {
        JSONObject response = httpUtil.getRequest(BASE_URL + "/" + id +"/detail", null);
        return response.getJSONObject("result");
    }

    /**
     * 获取指定属性的最新属性值，为空默认全查
     * @return
     */
    public JSONArray getPropertiesById(String deviceId , String[] properties){
        JSONObject response = httpUtil.postRequest(BASE_URL + "/"+ deviceId+"/properties/latest", properties);
        return response.getJSONArray("result");
    }

    /**
     * 获取指定设备指定属性的历史属性值列表
     * @return
     */
    public JSONObject getPropertyHisById(String deviceId , String property , CommonRequestParam param){
        JSONObject response = httpUtil.postRequest(BASE_URL + "/"+ deviceId+"/property"+"/"+property+QUERY, param);
        return response.getJSONObject("result");
    }

    /**
     * 获取指定属性的聚合值
     * @return
     */
    public JSONArray getAggPropertiesById(String deviceId , CommonAggRequest aggRequest){
        JSONObject response = httpUtil.postRequest(BASE_URL + "/"+ deviceId+"/agg"+QUERY, aggRequest);
        return response.getJSONArray("result");
    }

    @Override
    protected String getEndpoint() {
        return BASE_URL+QUERY;
    }

}