package org.jeecg.modules.leakage.ysrevenue.service.impl;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.leakage.ysrevenue.entity.YsRevenueDict;
import org.jeecg.modules.leakage.ysrevenue.service.IYsLoginServce;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @Author: chenqp
 * @Description
 * @Date: Created in 15:10 2025/8/7
 * @Modifeied By:
 */
@Service
public class YsLoginServiceImpl implements IYsLoginServce {

    @Value("${ys.loginUrl}")
    private String loginUrl;

    @Autowired
    private RedisTemplate redisTemplate;

    @Override
    public String loginGetToken() {
        // 1. 目标API地址
        String url = loginUrl+"/api/system/user/login/";

        // 2. 准备请求参数
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("username", "changqingadmin");
        params.add("password", "cqAdmin@123!@#v");

        // 3. 设置请求头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);
        RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory());
        ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
        JSONObject json = JSONObject.parseObject(response.getBody());
        String accessToken = json.getString("access_token");
        String type = json.getString("token_type");
        String token = type + " " + accessToken;
        redisTemplate.opsForValue().set(YsRevenueDict.YS_TOKEN, token, 1800, TimeUnit.SECONDS);
        return token;
    }

    @Override
    public List<Map<String,Object>> getCityList(int city) {
        List<Map<String,Object>> list = redisTemplate.opsForList().range(YsRevenueDict.YS_CITY_LIST, 0, -1);

        if (list.size() >0){
            return list;
        }
        String ysToken = "";
        Optional<Object> ysTokenObject = Optional.ofNullable(redisTemplate.opsForValue().get(YsRevenueDict.YS_TOKEN));
        if (ysTokenObject.isPresent()) {
            ysToken = ysTokenObject.get().toString();
        }
        if (StringUtils.isEmpty(ysToken)) {
            ysToken = loginGetToken();
        }
        String url =loginUrl + "/api/system/ad/list/";

        // 1. 创建 RestTemplate
        RestTemplate restTemplate = new RestTemplate();

        // 2. 设置 Headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON); // 必须设置 Content-Type: application/json
        headers.set("Authorization", ysToken); // 添加 Authorization 头

        // 3. 准备 JSON 请求体
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("id", city);
        // 4. 封装请求实体
        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(
                    url,
                    requestEntity,
                    String.class
            );
            JSONObject json = JSONObject.parseObject(response.getBody());
            JSONArray dataArray = json.getJSONObject("content").getJSONArray("data");

            // 3. 提取所有 id 并转为 List<Integer>
            List<Map<String, Object>> idList = new ArrayList<>();
            for (int i = 0; i < dataArray.size(); i++) {
                JSONObject item = dataArray.getJSONObject(i);
                int cityId = Integer.parseInt(item.getString("id"));
                String cityName = item.getString("name");

                Map<String, Object> cityMap = new HashMap<>();
                cityMap.put("id", cityId);
                cityMap.put("name", cityName);
                idList.add(cityMap);
            }
        redisTemplate.opsForList().rightPushAll(YsRevenueDict.YS_CITY_LIST, idList);
        redisTemplate.expire(YsRevenueDict.YS_CITY_LIST, 1, TimeUnit.DAYS);
        return idList;

    }

    @Override
    public List<Map<String,Object>> getWaterType() {
        List<Map<String,Object>> list = redisTemplate.opsForList().range(YsRevenueDict.YS_WATER_TYPE_LIST, 0, -1);

        if (list.size() > 0){
            return list;
        }
        String ysToken = "";
        Optional<Object> ysTokenObject = Optional.ofNullable(redisTemplate.opsForValue().get(YsRevenueDict.YS_TOKEN));
        if (ysTokenObject.isPresent()) {
            ysToken = ysTokenObject.get().toString();
        }
        if (StringUtils.isEmpty(ysToken)) {
            ysToken = loginGetToken();
        }
        String url = loginUrl + "/api/user/price/list/";

        // 1. 创建 RestTemplate
        RestTemplate restTemplate = new RestTemplate();

        // 2. 设置 Headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON); // 必须设置 Content-Type: application/json
        headers.set("Authorization", ysToken); // 添加 Authorization 头

        // 3. 准备 JSON 请求体
        Map<String, Object> requestBody = new HashMap<>();
        Map<String, Object> paginate = new HashMap<>();
        paginate.put("total", 0);
        paginate.put("page", 1);
        paginate.put("per_page", 20);
        
        Map<String, Object> params = new HashMap<>();
        params.put("ad_id", 0);
        params.put("params", "");
        
        requestBody.put("paginate", paginate);
        requestBody.put("params", params);
        
        // 4. 封装请求实体
        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(
                url,
                requestEntity,
                String.class
        );
        JSONObject json = JSONObject.parseObject(response.getBody());
        JSONArray dataArray = json.getJSONObject("content").getJSONArray("data");

        // 5. 提取所有 id 和 name 并转为 List<Map<String, Object>>
        List<Map<String, Object>> waterTypeList = new ArrayList<>();
        for (int i = 0; i < dataArray.size(); i++) {
            JSONObject item = dataArray.getJSONObject(i);
            int waterTypeId = Integer.parseInt(item.getString("id"));
            String waterTypeName = item.getString("name");

            Map<String, Object> waterTypeMap = new HashMap<>();
            waterTypeMap.put("id", waterTypeId);
            waterTypeMap.put("name", waterTypeName);
            waterTypeList.add(waterTypeMap);
        }
        
        redisTemplate.opsForList().rightPushAll(YsRevenueDict.YS_WATER_TYPE_LIST, waterTypeList);
        redisTemplate.expire(YsRevenueDict.YS_WATER_TYPE_LIST, 1, TimeUnit.DAYS);
        return waterTypeList;
    }

}
