package org.jeecg.modules.leakage.ysrevenue.service;

import com.alibaba.fastjson2.JSONObject;

import java.util.List;
import java.util.Map;

/**
 * @Author: chenqp
 * @Description
 * @Date: Created in 15:09 2025/8/7
 * @Modifeied By:
 */
public interface IYsLoginServce {


     String loginGetToken();

     List<Map<String,Object>> getCityList(int city);

     public List<Map<String,Object>> getWaterType();
}
