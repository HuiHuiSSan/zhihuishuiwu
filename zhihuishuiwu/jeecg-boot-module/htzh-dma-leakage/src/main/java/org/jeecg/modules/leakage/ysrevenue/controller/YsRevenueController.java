package org.jeecg.modules.leakage.ysrevenue.controller;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.htzh.common.jetlinks.common.entity.AggregationRequest;
import org.htzh.common.jetlinks.common.entity.CommonAggRequest;
import org.htzh.common.jetlinks.common.entity.DevicePropertyAggregation;
import org.htzh.common.jetlinks.common.enums.Aggregation;
import org.htzh.common.jetlinks.iot.service.DeviceService;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * 对接亿水营收系统接口
 * @Author: chenqp
 * @Description
 * @Date: Created in 14:01 2025/8/7
 * @Modifeied By:
 */


@Slf4j
@RestController
@RequestMapping("/revenue")
public class YsRevenueController {

    @Value("${ys.loginUrl}")
    private String loginUrl;
    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private IYsLoginServce ysLoginServce;
    @Autowired
    private DeviceService deviceService;

    private static final String WELL_VILLAGE_CACHE_KEY = "ys_revenue:well_village";
    private static final String WELL_VILLAGE_LOADING_KEY = WELL_VILLAGE_CACHE_KEY + ":loading";
    private static final long WELL_VILLAGE_LOADING_TTL_MINUTES = 10L;

    /***
     * 监管驾驶舱-全年用水
     * @return
     */
    @Operation(summary="监管驾驶舱-全年用水")
    @GetMapping("/selectUseWaterAllYear")
    public Result<List<Map<String,Object>>> selectUseWaterAllYear() {
        List<Map<String,Object>> list = redisTemplate.opsForList().range(YsRevenueDict.YS_USE_WATER_ALL_YEAR, 0, -1);

        if (list.size() >0){
            return Result.ok(list);
        }
        String ysToken = "";
        Optional<Object> ysTokenObject = Optional.ofNullable(redisTemplate.opsForValue().get(YsRevenueDict.YS_TOKEN));
        if (ysTokenObject.isPresent()) {
            ysToken =ysTokenObject.get().toString();
        }
        if (StringUtils.isEmpty(ysToken)){
            ysToken =ysLoginServce.loginGetToken();
        }
        String url =loginUrl+ "/api/statistics/industry/kpi/";

        // 1. 创建 RestTemplate
        RestTemplate restTemplate = new RestTemplate();

        // 2. 设置 Headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON); // 必须设置 Content-Type: application/json
        headers.set("Authorization", ysToken); // 添加 Authorization 头

        List<Map<String,Object>> cityList = ysLoginServce.getCityList(1536);
        // 获取所有用水类型（价格类型），用于同城累加
        List<Map<String,Object>> priceTypeList = ysLoginServce.getWaterType();
        List<Map<String,Object>> returnList =new ArrayList<>();
        cityList.forEach(i->{
            BigDecimal cityTotal = BigDecimal.ZERO;
            String currentYearMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
            Integer adId = Integer.parseInt(i.get("id").toString());

            for (Map<String,Object> priceType : priceTypeList) {
                Integer priceId = Integer.valueOf(String.valueOf(priceType.get("id")));

                // 3. 准备 JSON 请求体
                Map<String, Object> requestBody = new HashMap<>();
                requestBody.put("ad_id", adId);
                requestBody.put("price_id", priceId);
                requestBody.put("sch_date", currentYearMonth);

                // 4. 封装请求实体
                HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);

                // 5. 发送 POST 请求
                ResponseEntity<String> response = restTemplate.postForEntity(
                        url,
                        requestEntity,
                        String.class
                );

                JSONObject json = JSONObject.parseObject(response.getBody());
                JSONObject dataObject = json.getJSONObject("content").getJSONObject("data");

                BigDecimal value;
                try {
                    value = new BigDecimal(dataObject.getString("total_flow"));
                } catch (Exception e) {
                    value = BigDecimal.ZERO;
                }
                cityTotal = cityTotal.add(value);
            }

            Map<String, Object> waterMap = new HashMap<>();
            waterMap.put("useWater", cityTotal);
            waterMap.put("cityName", i.get("name"));
            returnList.add(waterMap);

        });
        redisTemplate.opsForList().rightPushAll(YsRevenueDict.YS_USE_WATER_ALL_YEAR, returnList);
        redisTemplate.expire(YsRevenueDict.YS_USE_WATER_ALL_YEAR, 1, TimeUnit.DAYS);
        return Result.ok(returnList);

    }

    /***
     * 运管驾驶舱-一张图-供水水量情况
     */
    @Operation(summary="运管驾驶舱-一张图-供水水量情况")
    @GetMapping("/selectProvideWater")
    public Result<Map<String,Object>> selectProvideWater() {
        if(redisTemplate.hasKey(YsRevenueDict.YS_PROVIDE_WATER)){
            Map<String,Object> map = redisTemplate.opsForHash().entries(YsRevenueDict.YS_PROVIDE_WATER);
            return Result.ok(map);
        }
        String ysToken = "";
        Optional<Object> ysTokenObject = Optional.ofNullable(redisTemplate.opsForValue().get(YsRevenueDict.YS_TOKEN));
        if (ysTokenObject.isPresent()) {
            ysToken =ysTokenObject.get().toString();
        }
        if (StringUtils.isEmpty(ysToken)){
            ysToken =ysLoginServce.loginGetToken();
        }
        String url =loginUrl+ "/api/statistics/industry/kpi/";

        // 1. 创建 RestTemplate
        RestTemplate restTemplate = new RestTemplate();

        // 2. 设置 Headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON); // 必须设置 Content-Type: application/json
        headers.set("Authorization", ysToken); // 添加 Authorization 头

        // 3. 循环所有用水类型，累加用户数
        List<Map<String,Object>> priceTypeList = ysLoginServce.getWaterType();
        String currentYearMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        long totalUserCount = 0L;
        for (Map<String,Object> priceType : priceTypeList) {
            Integer priceId = Integer.valueOf(String.valueOf(priceType.get("id")));

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("ad_id", 0);
            requestBody.put("price_id", priceId);
            requestBody.put("sch_date", currentYearMonth);

            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, requestEntity, String.class);

            JSONObject json = JSONObject.parseObject(response.getBody());
            JSONObject dataObject = json.getJSONObject("content").getJSONObject("data");
            try {
                String cntStr = dataObject.getString("user_count");
                if (cntStr != null) {
                    totalUserCount += Long.parseLong(cntStr);
                }
            } catch (Exception ignore) { }
        }

            Map<String, Object> waterMap = new HashMap<>();
            waterMap.put("userCount", totalUserCount);
            waterMap.put("provideWater",236);
            waterMap.put("provideArea",1644);
            waterMap.put("pipeLength",12000);
            waterMap.put("coverArea",236);
            waterMap.put("dailyWater",1644);

        redisTemplate.opsForHash().putAll(YsRevenueDict.YS_PROVIDE_WATER, waterMap);
        redisTemplate.expire(YsRevenueDict.YS_PROVIDE_WATER, 1, TimeUnit.DAYS);
        return Result.ok(waterMap);

    }


    /***
     * 运管驾驶舱-一张图-用水性质分类
     */
    @Operation(summary="运管驾驶舱-一张图-用水性质分类")
    @GetMapping("/selectUseWaterType")
    public Result<List<Map<String,Object>>> selectUseWaterType(@RequestParam Integer month) {
        String cacheKey = YsRevenueDict.YS_WATER_TYPE + ":" + month;
        if (redisTemplate.hasKey(cacheKey)){
            List<Map<String,Object>> cachedList = redisTemplate.opsForList().range(cacheKey, 0, -1);
            return Result.ok(cachedList);
        }
        String ysToken = "";
        Optional<Object> ysTokenObject = Optional.ofNullable(redisTemplate.opsForValue().get(YsRevenueDict.YS_TOKEN));
        if (ysTokenObject.isPresent()) {
            ysToken =ysTokenObject.get().toString();
        }
        if (StringUtils.isEmpty(ysToken)){
            ysToken =ysLoginServce.loginGetToken();
        }
        String url =loginUrl+ "/api/statistics/industry/flow_trend/";

        // 1. 创建 RestTemplate
        RestTemplate restTemplate = new RestTemplate();

        // 2. 设置 Headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON); // 必须设置 Content-Type: application/json
        headers.set("Authorization", ysToken); // 添加 Authorization 头

        // 价格类型列表
        List<Map<String,Object>> priceTypeList = ysLoginServce.getWaterType();
        List<Map<String,Object>> resultList = new ArrayList<>();
        // 当前年份（按接口示例为年份维度）
        String currentYear = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy"));

        for (Map<String,Object> priceType : priceTypeList) {
            Integer priceId = Integer.valueOf(String.valueOf(priceType.get("id")));
            String priceName = String.valueOf(priceType.get("name"));
            
            // 3. 准备 JSON 请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("ad_id", 0);
            requestBody.put("price_id", priceId);
            requestBody.put("sch_date", currentYear);

            // 4. 封装请求实体
            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);

            // 5. 发送 POST 请求
            ResponseEntity<String> response = restTemplate.postForEntity(
                    url,
                    requestEntity,
                    String.class
            );

            JSONObject json = JSONObject.parseObject(response.getBody());
            JSONObject dataObject = json.getJSONObject("content").getJSONObject("data");
            // time_list 为月份列表（如 [1..12]），需要查找传入的 month 所在的位置
            JSONArray timeList = dataObject.getJSONArray("time_list");
            int monthIndex = -1;
            for (int i = 0; i < timeList.size(); i++) {
                if (Objects.equals(timeList.getInteger(i), month)) {
                    monthIndex = i;
                    break;
                }
            }
            if (monthIndex < 0) {
                continue; // 未找到对应月份，略过
            }

            // 数据对象除 time_list 外，其他 key 对应一个数组（本次 price 的曲线数据）
            BigDecimal monthValueForThisPrice = BigDecimal.ZERO;
            for (Map.Entry<String, Object> entry : dataObject.entrySet()) {
                String key = entry.getKey();
                if ("time_list".equals(key)) {
                    continue;
                }
                Object val = entry.getValue();
                if (val instanceof JSONArray) {
                    JSONArray arr = (JSONArray) val;
                    if (monthIndex < arr.size()) {
                        String vStr = String.valueOf(arr.getBigDecimal(monthIndex));
                        try {
                            monthValueForThisPrice = new BigDecimal(vStr);
                        } catch (Exception ignore) {
                            monthValueForThisPrice = BigDecimal.ZERO;
                        }
                        break; // 取到第一条曲线即可
                    }
                }
            }
            
            // 为每个用水类型创建一个数据项
            Map<String, Object> waterTypeData = new HashMap<>();
            waterTypeData.put("typeName", priceName);
            waterTypeData.put("typeId", priceId);
            waterTypeData.put("value", monthValueForThisPrice);
            waterTypeData.put("month", month);
            resultList.add(waterTypeData);
        }

        // 写入缓存（按月）
        redisTemplate.opsForList().rightPushAll(cacheKey, resultList);
        redisTemplate.expire(cacheKey, 1, TimeUnit.DAYS);

        return Result.ok(resultList);

    }

    /***
     * 运管驾驶舱-营收专题-水量趋势（居民2.9元）
     *
     */
    @Operation(summary="运管驾驶舱-营收专题-水量趋势（居民2.9元）")
    @GetMapping("/selectWaterTrend")
    public Result<Map<String, Object>> selectWaterTrend() {
        int currentYearInt = LocalDate.now().getYear();
        int lastYearInt = currentYearInt - 1;
        String currentYear = String.valueOf(currentYearInt);
        String lastYear = String.valueOf(lastYearInt);

        String cacheKey = YsRevenueDict.YS_WATER_TYPE + ":trend:" + currentYear;
        if (redisTemplate.hasKey(cacheKey)) {
            Object cached = redisTemplate.opsForValue().get(cacheKey);
            if (cached != null) {
                Map<String, Object> cachedMap = JSONObject.parseObject(String.valueOf(cached));
                return Result.ok(cachedMap);
            }
        }

        String ysToken = "";
        Optional<Object> ysTokenObject = Optional.ofNullable(redisTemplate.opsForValue().get(YsRevenueDict.YS_TOKEN));
        if (ysTokenObject.isPresent()) {
            ysToken = ysTokenObject.get().toString();
        }
        if (StringUtils.isEmpty(ysToken)) {
            ysToken = ysLoginServce.loginGetToken();
        }

        String url = loginUrl + "/api/statistics/industry/flow_trend/";

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", ysToken);

        // 初始化 12 个月的数组
        BigDecimal[] currTotals = new BigDecimal[12];
        BigDecimal[] lastTotals = new BigDecimal[12];
        Arrays.fill(currTotals, BigDecimal.ZERO);
        Arrays.fill(lastTotals, BigDecimal.ZERO);

        // 查询今年数据
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("ad_id", 1536);
        requestBody.put("price_id", 1);
        requestBody.put("sch_date", currentYear);

        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(url, requestEntity, String.class);

        JSONObject json = JSONObject.parseObject(response.getBody());
        JSONObject dataObject = json.getJSONObject("content").getJSONObject("data");
        
        // 获取"居民2.9元"字段的值
        Object resident29Obj = dataObject.get("居民2.9元");
        if (resident29Obj instanceof JSONArray) {
            JSONArray series = (JSONArray) resident29Obj;
            for (int i = 0; i < series.size() && i < 12; i++) {
                BigDecimal v;
                try {
                    v = series.getBigDecimal(i);
                } catch (Exception e) {
                    v = BigDecimal.ZERO;
                }
                currTotals[i] = v == null ? BigDecimal.ZERO : v;
            }
        }

        // 查询去年数据
        requestBody.put("sch_date", lastYear);
        requestEntity = new HttpEntity<>(requestBody, headers);
        response = restTemplate.postForEntity(url, requestEntity, String.class);

        json = JSONObject.parseObject(response.getBody());
        dataObject = json.getJSONObject("content").getJSONObject("data");
        
        // 获取"居民2.9元"字段的值
        resident29Obj = dataObject.get("居民2.9元");
        if (resident29Obj instanceof JSONArray) {
            JSONArray series = (JSONArray) resident29Obj;
            for (int i = 0; i < series.size() && i < 12; i++) {
                BigDecimal v;
                try {
                    v = series.getBigDecimal(i);
                } catch (Exception e) {
                    v = BigDecimal.ZERO;
                }
                lastTotals[i] = v == null ? BigDecimal.ZERO : v;
            }
        }

        // 组装返回
        List<Integer> months = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            months.add(i);
        }
        List<BigDecimal> currList = Arrays.asList(currTotals);
        List<BigDecimal> lastList = Arrays.asList(lastTotals);

        Map<String, Object> result = new HashMap<>();
        result.put("months", months);
        result.put("currentYear", currentYearInt);
        result.put("lastYear", lastYearInt);
        result.put("currentValues", currList);
        result.put("lastValues", lastList);

        // 缓存一天
        redisTemplate.opsForValue().set(cacheKey, JSONObject.toJSONString(result), 1, TimeUnit.DAYS);

        return Result.ok(result);
    }

    /***
     * 运管驾驶舱-营收专题-售水数据
     *
     */
    @Operation(summary="运管驾驶舱-营收专题-售水数据")
    @GetMapping("/selectUseWaterTypeYoY")
    public Result<Map<String, Object>> selectUseWaterTypeYoY() {
        int currentYearInt = LocalDate.now().getYear();
        int lastYearInt = currentYearInt - 1;
        String currentYear = String.valueOf(currentYearInt);
        String lastYear = String.valueOf(lastYearInt);

        String cacheKey = YsRevenueDict.YS_WATER_TYPE + ":yoy:" + currentYear;
        if (redisTemplate.hasKey(cacheKey)) {
            Object cached = redisTemplate.opsForValue().get(cacheKey);
            if (cached != null) {
                Map<String, Object> cachedMap = JSONObject.parseObject(String.valueOf(cached));
                return Result.ok(cachedMap);
            }
        }

        String ysToken = "";
        Optional<Object> ysTokenObject = Optional.ofNullable(redisTemplate.opsForValue().get(YsRevenueDict.YS_TOKEN));
        if (ysTokenObject.isPresent()) {
            ysToken = ysTokenObject.get().toString();
        }
        if (StringUtils.isEmpty(ysToken)) {
            ysToken = ysLoginServce.loginGetToken();
        }

        String url = loginUrl + "/api/statistics/industry/flow_trend/";

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", ysToken);

        // 初始化 12 个月的合计数组
        BigDecimal[] currTotals = new BigDecimal[12];
        BigDecimal[] lastTotals = new BigDecimal[12];
        Arrays.fill(currTotals, BigDecimal.ZERO);
        Arrays.fill(lastTotals, BigDecimal.ZERO);

        // 获取用水价格类型（用水类型），后续同月合计
        List<Map<String, Object>> priceTypeList = ysLoginServce.getWaterType();

        // 查询指定年份（当年）并合计
        for (Map<String, Object> priceType : priceTypeList) {
            Integer priceId = Integer.valueOf(String.valueOf(priceType.get("id")));

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("ad_id", 0);
            requestBody.put("price_id", priceId);
            requestBody.put("sch_date", currentYear);

            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, requestEntity, String.class);

            JSONObject json = JSONObject.parseObject(response.getBody());
            JSONObject dataObject = json.getJSONObject("content").getJSONObject("data");
            JSONArray timeList = dataObject.getJSONArray("time_list");

            // 取第一条曲线数据（除 time_list 外的数组字段）
            JSONArray series = null;
            for (Map.Entry<String, Object> entry : dataObject.entrySet()) {
                if (!"time_list".equals(entry.getKey()) && entry.getValue() instanceof JSONArray) {
                    series = (JSONArray) entry.getValue();
                    break;
                }
            }
            if (series == null) {
                continue;
            }

            for (int i = 0; i < timeList.size() && i < series.size(); i++) {
                Integer m = timeList.getInteger(i);
                if (m != null && m >= 1 && m <= 12) {
                    BigDecimal v;
                    try {
                        v = series.getBigDecimal(i);
                    } catch (Exception e) {
                        v = BigDecimal.ZERO;
                    }
                    currTotals[m - 1] = currTotals[m - 1].add(v == null ? BigDecimal.ZERO : v);
                }
            }
        }

        // 查询上一年份并合计
        for (Map<String, Object> priceType : priceTypeList) {
            Integer priceId = Integer.valueOf(String.valueOf(priceType.get("id")));

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("ad_id", 0);
            requestBody.put("price_id", priceId);
            requestBody.put("sch_date", lastYear);

            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, requestEntity, String.class);

            JSONObject json = JSONObject.parseObject(response.getBody());
            JSONObject dataObject = json.getJSONObject("content").getJSONObject("data");
            JSONArray timeList = dataObject.getJSONArray("time_list");

            JSONArray series = null;
            for (Map.Entry<String, Object> entry : dataObject.entrySet()) {
                if (!"time_list".equals(entry.getKey()) && entry.getValue() instanceof JSONArray) {
                    series = (JSONArray) entry.getValue();
                    break;
                }
            }
            if (series == null) {
                continue;
            }

            for (int i = 0; i < timeList.size() && i < series.size(); i++) {
                Integer m = timeList.getInteger(i);
                if (m != null && m >= 1 && m <= 12) {
                    BigDecimal v;
                    try {
                        v = series.getBigDecimal(i);
                    } catch (Exception e) {
                        v = BigDecimal.ZERO;
                    }
                    lastTotals[m - 1] = lastTotals[m - 1].add(v == null ? BigDecimal.ZERO : v);
                }
            }
        }

        // 组装返回
        List<Integer> months = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            months.add(i);
        }
        List<BigDecimal> currList = Arrays.asList(currTotals);
        List<BigDecimal> lastList = Arrays.asList(lastTotals);

        // 同比百分比 (current-last)/last*100，四舍五入保留两位
        List<BigDecimal> yoyRates = new ArrayList<>(12);
        for (int i = 0; i < 12; i++) {
            BigDecimal last = lastTotals[i] == null ? BigDecimal.ZERO : lastTotals[i];
            BigDecimal curr = currTotals[i] == null ? BigDecimal.ZERO : currTotals[i];
            BigDecimal rate;
            if (last.compareTo(BigDecimal.ZERO) == 0) {
                // 上年为0：若本年也为0 => 0，否则返回0避免除0（如需100%等特殊规则可告知）
                rate = BigDecimal.ZERO;
            } else {
                rate = curr.subtract(last)
                        .divide(last, 6, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100"))
                        .setScale(2, RoundingMode.HALF_UP);
            }
            yoyRates.add(rate);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("months", months);
        result.put("currentYear", currentYearInt);
        result.put("lastYear", lastYearInt);
        result.put("currentValues", currList);
        result.put("lastValues", lastList);
//        result.put("yoyRates", yoyRates);

        // 缓存一天
        redisTemplate.opsForValue().set(cacheKey, JSONObject.toJSONString(result), 1, TimeUnit.DAYS);

        return Result.ok(result);
    }

    /***
     * 运管驾驶舱-营收专题-水量构成
     * year 可选，不传默认当前年
     */
    @Operation(summary="运管驾驶舱-营收专题-水量构成")
    @GetMapping("/selectWaterComposition")
    public Result<List<Map<String,Object>>> selectWaterComposition() {
        int targetYear =LocalDate.now().getYear();
        String yearStr = String.valueOf(targetYear);

        String cacheKey = YsRevenueDict.YS_WATER_TYPE + ":composition:" + yearStr;
        if (redisTemplate.hasKey(cacheKey)){
            List<Map<String,Object>> cachedList = redisTemplate.opsForList().range(cacheKey, 0, -1);
            return Result.ok(cachedList);
        }

        String ysToken = "";
        Optional<Object> ysTokenObject = Optional.ofNullable(redisTemplate.opsForValue().get(YsRevenueDict.YS_TOKEN));
        if (ysTokenObject.isPresent()) {
            ysToken =ysTokenObject.get().toString();
        }
        if (StringUtils.isEmpty(ysToken)){
            ysToken =ysLoginServce.loginGetToken();
        }

        String url =loginUrl+ "/api/statistics/industry/flow_trend/";

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", ysToken);

        List<Map<String,Object>> priceTypeList = ysLoginServce.getWaterType();
        List<Map<String,Object>> resultList = new ArrayList<>();

        for (Map<String,Object> priceType : priceTypeList) {
            Integer priceId = Integer.valueOf(String.valueOf(priceType.get("id")));
            String priceName = String.valueOf(priceType.get("name"));

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("ad_id", 0);
            requestBody.put("price_id", priceId);
            requestBody.put("sch_date", yearStr);

            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(
                    url,
                    requestEntity,
                    String.class
            );

            JSONObject json = JSONObject.parseObject(response.getBody());
            JSONObject dataObject = json.getJSONObject("content").getJSONObject("data");

            // 找到第一条曲线数据（除 time_list 外）
            JSONArray series = null;
            for (Map.Entry<String, Object> entry : dataObject.entrySet()) {
                if (!"time_list".equals(entry.getKey()) && entry.getValue() instanceof JSONArray) {
                    series = (JSONArray) entry.getValue();
                    break;
                }
            }
            BigDecimal totalForType = BigDecimal.ZERO;
            if (series != null) {
                for (int i = 0; i < series.size(); i++) {
                    try {
                        BigDecimal v = series.getBigDecimal(i);
                        if (v != null) {
                            totalForType = totalForType.add(v);
                        }
                    } catch (Exception ignore) { }
                }
            }

            Map<String, Object> item = new HashMap<>();
            item.put("typeName", priceName);
            item.put("typeId", priceId);
            item.put("value", totalForType);
            item.put("year", targetYear);
            resultList.add(item);
        }

        // 缓存一天
        if (!resultList.isEmpty()) {
            redisTemplate.opsForList().rightPushAll(cacheKey, resultList);
            redisTemplate.expire(cacheKey, 1, TimeUnit.DAYS);
        }

        return Result.ok(resultList);
    }

    /***
     * 运管驾驶舱-营收专题-收费统计
     *
     */
    @Operation(summary="运管驾驶舱-营收专题-收费统计")
    @GetMapping("/selectChargeStatistics")
    public Result<List<Map<String,Object>>> selectChargeStatistics() {
        String cacheKey = YsRevenueDict.YS_WATER_TYPE + ":charge_stats";
        if (redisTemplate.hasKey(cacheKey)){
            List<Map<String,Object>> cachedList = redisTemplate.opsForList().range(cacheKey, 0, -1);
            return Result.ok(cachedList);
        }

        String ysToken = "";
        Optional<Object> ysTokenObject = Optional.ofNullable(redisTemplate.opsForValue().get(YsRevenueDict.YS_TOKEN));
        if (ysTokenObject.isPresent()) {
            ysToken = ysTokenObject.get().toString();
        }
        if (StringUtils.isEmpty(ysToken)){
            ysToken = ysLoginServce.loginGetToken();
        }

        String url = loginUrl + "/api/water/cost/kpi/";

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", ysToken);

        // 准备请求参数
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("ad_id", 0);
        // 使用今年1月1日作为开始日期
        String currentYearStartDate = LocalDate.now().withMonth(1).withDayOfMonth(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        requestBody.put("start_date", currentYearStartDate);
        requestBody.put("end_date", new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        requestBody.put("price_id", 0);
        requestBody.put("water_type_id", 0);
        requestBody.put("pay_way", "");
        requestBody.put("sch_type", "1");
        requestBody.put("state", "");
        requestBody.put("operator", "");
        requestBody.put("params", "");

        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(
                url,
                requestEntity,
                String.class
        );

        JSONObject json = JSONObject.parseObject(response.getBody());
        log.info("收费数据返回值-----"+json.toJSONString());
        JSONArray dataArray = json.getJSONObject("content").getJSONArray("data");

        List<Map<String,Object>> resultList = new ArrayList<>();

        for (int i = 0; i < dataArray.size(); i++) {
            JSONObject item = dataArray.getJSONObject(i);
            String payWay = item.getString("pay_way");
            BigDecimal amount = item.getBigDecimal("amount");
                Map<String, Object> pieItem = new HashMap<>();
                pieItem.put("name", payWay);
                pieItem.put("value", amount);
                resultList.add(pieItem);

        }

        // 缓存一天
        if (!resultList.isEmpty()) {
            redisTemplate.opsForList().rightPushAll(cacheKey, resultList);
            redisTemplate.expire(cacheKey, 1, TimeUnit.DAYS);
        }

        return Result.ok(resultList);
    }

    /***
     * 运管驾驶舱-营收专题-水费回收率
     * 
     */
    @Operation(summary="运管驾驶舱-营收专题-水费回收率")
    @GetMapping("/selectWaterFeeRecoveryRate")
    public Result<List<Map<String,Object>>> selectWaterFeeRecoveryRate() {
        String cacheKey = YsRevenueDict.YS_WATER_TYPE + ":recovery_rate";
        if (redisTemplate.hasKey(cacheKey)){
            List<Map<String,Object>> cachedList = redisTemplate.opsForList().range(cacheKey, 0, -1);
            return Result.ok(cachedList);
        }

        String ysToken = "";
        Optional<Object> ysTokenObject = Optional.ofNullable(redisTemplate.opsForValue().get(YsRevenueDict.YS_TOKEN));
        if (ysTokenObject.isPresent()) {
            ysToken = ysTokenObject.get().toString();
        }
        if (StringUtils.isEmpty(ysToken)){
            ysToken = ysLoginServce.loginGetToken();
        }

        String url = loginUrl + "/api/statistics/analysis/table/";

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", ysToken);

        List<Map<String,Object>> resultList = new ArrayList<>();
        int currentYear = LocalDate.now().getYear();

        // 循环查询今年12个月的数据
        for (int month = 1; month <= 12; month++) {
            String schDate = String.format("%d-%02d", currentYear, month);
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("ad_id", 1536);
            requestBody.put("sch_type", "month");
            requestBody.put("sch_date", schDate);

            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(
                    url,
                    requestEntity,
                    String.class
            );

            JSONObject json = JSONObject.parseObject(response.getBody());
            JSONArray dataArray = json.getJSONObject("content").getJSONArray("data");

            BigDecimal totalReceivable = BigDecimal.ZERO;  // 应收金额（total_cost累加）
            BigDecimal totalReceived = BigDecimal.ZERO;    // 实收金额（pre_amount累加）

            // 累加所有街道的数据
            for (int i = 0; i < dataArray.size(); i++) {
                JSONObject item = dataArray.getJSONObject(i);
                
                BigDecimal totalCost = item.getBigDecimal("total_cost");
                BigDecimal preAmount = item.getBigDecimal("pre_amount");
                
                if (totalCost != null) {
                    totalReceivable = totalReceivable.add(totalCost);
                }
                if (preAmount != null) {
                    totalReceived = totalReceived.add(preAmount);
                }
            }

            // 计算回收率
            BigDecimal recoveryRate = BigDecimal.ZERO;
            if (totalReceivable.compareTo(BigDecimal.ZERO) > 0) {
                recoveryRate = totalReceived.divide(totalReceivable, 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100"))
                        .setScale(2, RoundingMode.HALF_UP);
            }

            Map<String, Object> monthData = new HashMap<>();
            monthData.put("month", month);
            monthData.put("year", currentYear);
            monthData.put("schDate", schDate);
            monthData.put("totalReceivable", totalReceivable);
            monthData.put("totalReceived", totalReceived);
            monthData.put("recoveryRate", recoveryRate);
            
            resultList.add(monthData);
        }

        // 缓存一天
        if (!resultList.isEmpty()) {
            redisTemplate.opsForList().rightPushAll(cacheKey, resultList);
            redisTemplate.expire(cacheKey, 1, TimeUnit.DAYS);
        }

        return Result.ok(resultList);
    }

    /**
     * 报警数据统计
     */
    @Operation(summary="运管驾驶舱-营收专题-报警数据统计")
    @GetMapping("/selectAlarmStatistics")
    public Result<List<Map<String, Object>>> selectAlarmStatistics() {
        String cacheKey =YsRevenueDict.YS_ALARM_TYPE;
        List<Map<String,Object>> list = redisTemplate.opsForList().range(cacheKey, 0, -1);

        if (list.size() >0){
            return Result.ok(list);
        }
        String ysToken = "";
        Optional<Object> ysTokenObject = Optional.ofNullable(redisTemplate.opsForValue().get(YsRevenueDict.YS_TOKEN));
        if (ysTokenObject.isPresent()) {
            ysToken =ysTokenObject.get().toString();
        }
        if (StringUtils.isEmpty(ysToken)){
            ysToken =ysLoginServce.loginGetToken();
        }
        try {
            RestTemplate restTemplate = new RestTemplate();
            ObjectMapper objectMapper = new ObjectMapper();
            List<Map<String, Object>> resultList = new ArrayList<>();
            

            // 1. 调用报警类型列表接口
            String alarmTypeUrl = loginUrl + "/api/alarm/type/list/";
            Map<String, Object> alarmTypeParams = new HashMap<>();
            alarmTypeParams.put("total", 0);
            alarmTypeParams.put("page", 1);
            alarmTypeParams.put("per_page", 100);
            alarmTypeParams.put("is_all", true);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", ysToken); // 添加 Authorization 头

            HttpEntity<Map<String, Object>> alarmTypeRequest = new HttpEntity<>(alarmTypeParams, headers);
            
            ResponseEntity<String> alarmTypeResponse = restTemplate.postForEntity(alarmTypeUrl, alarmTypeRequest, String.class);
            Map<String, Object> alarmTypeResult = objectMapper.readValue(alarmTypeResponse.getBody(), new TypeReference<Map<String, Object>>() {});
            
            if (alarmTypeResult.get("code").equals(200)) {
                Map<String, Object> content = (Map<String, Object>) alarmTypeResult.get("content");
                List<Map<String, Object>> alarmTypes = (List<Map<String, Object>>) content.get("data");
                
                // 2. 循环调用报警历史列表接口
                for (Map<String, Object> alarmType : alarmTypes) {
                    String codekey = (String) alarmType.get("codekey");
                    String typeName = (String) alarmType.get("type_name");
                    
                    String alarmHistoryUrl = loginUrl + "/api/message/message_home/alarm_his_list/";
                    Map<String, Object> alarmHistoryParams = new HashMap<>();
                    
                    // 构建paginate参数
                    Map<String, Object> paginate = new HashMap<>();
                    paginate.put("total", 0);
                    paginate.put("page", 1);
                    paginate.put("per_page", 20);
                    paginate.put("is_all", false);
                    
                    // 构建params参数
                    Map<String, Object> params = new HashMap<>();
                    params.put("ad_id", "");
                    params.put("title", "");
                    params.put("alarm_assort", "3");
                    params.put("alarm_type", codekey);
                    params.put("status", "");
                    
                    alarmHistoryParams.put("paginate", paginate);
                    alarmHistoryParams.put("params", params);
                    
                    HttpEntity<Map<String, Object>> alarmHistoryRequest = new HttpEntity<>(alarmHistoryParams, headers);
                    ResponseEntity<String> alarmHistoryResponse = restTemplate.postForEntity(alarmHistoryUrl, alarmHistoryRequest, String.class);
                    Map<String, Object> alarmHistoryResult = objectMapper.readValue(alarmHistoryResponse.getBody(), new TypeReference<Map<String, Object>>() {});
                    
                    if (alarmHistoryResult.get("code").equals(200)) {
                        Map<String, Object> historyContent = (Map<String, Object>) alarmHistoryResult.get("content");
                        Integer total = (Integer) historyContent.get("total");
                        
                        // 构建返回数据
                        Map<String, Object> resultItem = new HashMap<>();
                        resultItem.put("typeName", typeName);
                        resultItem.put("total", total);
                        resultList.add(resultItem);
                    }
                }
            }
            // 缓存一天
            if (!resultList.isEmpty()) {
                redisTemplate.opsForList().rightPushAll(cacheKey, resultList);
                redisTemplate.expire(cacheKey, 1, TimeUnit.DAYS);
            }

            return Result.OK(resultList);
        } catch (Exception e) {
            log.error("报警数据统计失败", e);
            return Result.error("报警数据统计失败: " + e.getMessage());
        }
    }

//    /**
//     * 根据表井id获取用户数据
//     */
//    @Operation(summary="GIS一张图-根据表井id获取用户数据")
//    @GetMapping("/selectWellVillageUsers")
//    public Result<List<Map<String, Object>>> selectWellVillageUsers(@RequestParam Integer id) {
//        try {
//            // 1. 从Redis获取address数组
//            String addressesCacheKey = "ys_revenue:well_village:addresses";
//            Object addressesObj = redisTemplate.opsForHash().get(addressesCacheKey, String.valueOf(id));
//            List<Map<String, Object>> allUsersList = new ArrayList<>();
//            if (addressesObj == null) {
//                    return Result.ok(allUsersList);
//            }
//
//            List<String> addressList = (List<String>) addressesObj;
//            if (addressList.isEmpty()) {
//                return Result.ok(new ArrayList<>());
//            }
//
//            // 2. 从Redis获取用户数据缓存
//            String usersCacheKey = "ys_revenue:well_village:users";
//
//            // 3. 根据address列表匹配用户
//            for (String address : addressList) {
//                Object usersObj = redisTemplate.opsForHash().get(usersCacheKey, address);
//
//                // 获取设备数据
//                com.alibaba.fastjson.JSONArray deviceProperties = deviceService.getPropertiesById(address, null);
//
//                // 将设备属性数组转换为Map（property作为key，value作为值）
//                Map<String, Object> deviceDataMap = new HashMap<>();
//                if (deviceProperties != null && deviceProperties.size() > 0) {
//                    for (int i = 0; i < deviceProperties.size(); i++) {
//                        com.alibaba.fastjson.JSONObject prop = deviceProperties.getJSONObject(i);
//                        String property = prop.getString("property");
//                        Object value = prop.get("value");
//
//                        // 使用property作为key，添加到map中，加上device_前缀避免与用户字段冲突
//                        if (property != null) {
//                            deviceDataMap.put("device_" + property, value);
//                        }
//                    }
//                }
//
//                if (usersObj != null) {
//                    List<Map<String, Object>> users = (List<Map<String, Object>>) usersObj;
//
//                    // 将设备数据平铺到每个用户信息中
//                    for (Map<String, Object> user : users) {
//                        // 添加所有设备属性到用户数据中
//                        user.putAll(deviceDataMap);
//                    }
//
//                    allUsersList.addAll(users);
//                }
//            }
//
//            log.info("项目ID: {} 共查询到 {} 个用户", id, allUsersList.size());
//            return Result.ok(allUsersList);
//
//        } catch (Exception e) {
//            log.error("获取项目用户列表失败，项目ID: {}", id, e);
//            return Result.error("获取项目用户列表失败: " + e.getMessage());
//        }
//    }

    /**
     * 农村表井数据统计
     */
    @Operation(summary="GIS一张图-农村表井数据统计")
    @GetMapping("/selectWellVillageStatistics")
    public Result<List<Map<String, Object>>> selectWellVillageStatistics() {
        Map<Object, Object> cachedData = redisTemplate.opsForHash().entries(WELL_VILLAGE_CACHE_KEY);
        if (cachedData != null && !cachedData.isEmpty()) {
            List<Map<String, Object>> resultList = new ArrayList<>();
            for (Object value : cachedData.values()) {
                resultList.add((Map<String, Object>) value);
            }
            return Result.ok(resultList);
        }

        boolean triggerBuild = Boolean.TRUE.equals(
            redisTemplate.opsForValue().setIfAbsent(
                WELL_VILLAGE_LOADING_KEY,
                "1",
                WELL_VILLAGE_LOADING_TTL_MINUTES,
                TimeUnit.MINUTES
            )
        );

        if (triggerBuild) {
            log.info("未命中农村表井缓存，开始异步构建缓存数据");
            CompletableFuture.runAsync(() -> {
                try {
                    buildWellVillageStatisticsCache();
                } catch (Exception ex) {
                    log.error("异步构建农村表井缓存失败", ex);
                } finally {
                    redisTemplate.delete(WELL_VILLAGE_LOADING_KEY);
                }
            });
        } else {
            log.debug("农村表井缓存正在构建中，直接返回占位响应");
        }

        Result<List<Map<String, Object>>> placeholder = Result.ok(new ArrayList<>());
        placeholder.setMessage("数据正在加载，请稍后刷新");
        return placeholder;
    }

    private void buildWellVillageStatisticsCache() {
        String ysToken = resolveYsToken();
        if (StringUtils.isEmpty(ysToken)) {
            log.error("无法获取亿水系统Token，终止农村表井数据缓存构建");
            return;
        }

        try {
            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", ysToken);

            String projectTypeUrl = loginUrl + "/api/project/type/list/";
            Map<String, Object> projectTypeParams = new HashMap<>();
            projectTypeParams.put("total", 0);
            projectTypeParams.put("page", 1);
            projectTypeParams.put("per_page", 20);
            projectTypeParams.put("is_all", true);

            HttpEntity<Map<String, Object>> projectTypeRequest = new HttpEntity<>(projectTypeParams, headers);
            ResponseEntity<String> projectTypeResponse = restTemplate.postForEntity(projectTypeUrl, projectTypeRequest, String.class);

            JSONObject projectTypeJson = JSONObject.parseObject(projectTypeResponse.getBody());
            JSONArray projectTypeData = projectTypeJson.getJSONObject("content").getJSONArray("data");

            Integer wellVillageTypeId = null;
            for (int i = 0; i < projectTypeData.size(); i++) {
                JSONObject typeItem = projectTypeData.getJSONObject(i);
                if ("农村表井".equals(typeItem.getString("name"))) {
                    wellVillageTypeId = typeItem.getInteger("id");
                    break;
                }
            }

            if (wellVillageTypeId == null) {
                log.warn("未找到农村表井类型，终止缓存构建");
                return;
            }

            String projectListUrl = loginUrl + "/api/project/list/";
            Map<String, Object> projectListParams = new HashMap<>();
            projectListParams.put("type_id", wellVillageTypeId);
            projectListParams.put("params", "");
            projectListParams.put("ad_id", 0);

            Map<String, Object> paginate = new HashMap<>();
            paginate.put("total", 0);
            paginate.put("page", 1);
            paginate.put("per_page", 5000);
            projectListParams.put("paginate", paginate);

            HttpEntity<Map<String, Object>> projectListRequest = new HttpEntity<>(projectListParams, headers);
            ResponseEntity<String> projectListResponse = restTemplate.postForEntity(projectListUrl, projectListRequest, String.class);

            JSONObject projectListJson = JSONObject.parseObject(projectListResponse.getBody());
            JSONArray projectListData = projectListJson.getJSONObject("content").getJSONArray("data");

            List<Map<String, Object>> resultList = new ArrayList<>();
            Map<String, Object> hashData = new HashMap<>();
            Map<String, Object> devicesHashData = new HashMap<>();
            Map<String, Object> addressesHashData = new HashMap<>();
            int totalDeviceCount = 0;

            for (int i = 0; i < projectListData.size(); i++) {
                JSONObject project = projectListData.getJSONObject(i);
                Integer projectId = project.getInteger("id");

                String deviceUrl = loginUrl + "/api/device/communicate/list/";
                Map<String, Object> deviceParams = new HashMap<>();
                deviceParams.put("project_id", projectId);

                Map<String, Object> devicePaginate = new HashMap<>();
                devicePaginate.put("total", 0);
                devicePaginate.put("page", 1);
                devicePaginate.put("per_page", 1000);
                devicePaginate.put("is_all", true);
                deviceParams.put("paginate", devicePaginate);

                HttpEntity<Map<String, Object>> deviceRequest = new HttpEntity<>(deviceParams, headers);
                ResponseEntity<String> deviceResponse = restTemplate.postForEntity(deviceUrl, deviceRequest, String.class);

                JSONObject deviceJson = JSONObject.parseObject(deviceResponse.getBody());
                JSONArray deviceData = deviceJson.getJSONObject("content").getJSONArray("data");

                totalDeviceCount += deviceData.size();

                List<String> addressList = new ArrayList<>();
                for (int j = 0; j < deviceData.size(); j++) {
                    JSONObject device = deviceData.getJSONObject(j);
                    String address = device.getString("address");
                    if (address != null && !address.isEmpty()) {
                        addressList.add(address);
                    }
                }

                Map<String, Object> wellData = new HashMap<>();
                wellData.put("id", projectId);
                wellData.put("name", project.getString("name"));
                wellData.put("lat", project.getString("latitude"));
                wellData.put("lng", project.getString("longitude"));
                wellData.put("region", project.getString("ad_code"));
                wellData.put("type_name", project.getString("type_name"));
                wellData.put("type_code", project.getString("type_code"));

                resultList.add(wellData);
                hashData.put(String.valueOf(projectId), wellData);
                devicesHashData.put(String.valueOf(projectId), deviceData);
                addressesHashData.put(String.valueOf(projectId), addressList);
            }

            String userListUrl = loginUrl + "/api/water/user/list/";
            Map<String, List<Map<String, Object>>> usersHashData = new HashMap<>();

            for (int isVillageMaster = 0; isVillageMaster <= 1; isVillageMaster++) {
                Map<String, Object> requestBody = new HashMap<>();

                Map<String, Object> paginate1 = new HashMap<>();
                paginate1.put("total", 0);
                paginate1.put("page", 1);
                paginate1.put("per_page", 5000);
                requestBody.put("paginate", paginate1);

                Map<String, Object> params = new HashMap<>();
                params.put("ad_id", 0);
                params.put("credit_id", 0);
                params.put("params", "");
                params.put("meter_no", "");
                params.put("water_type_id", 0);
                params.put("price_id", 0);
                params.put("is_village_master", isVillageMaster);
                requestBody.put("params", params);

                HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);
                ResponseEntity<String> response = restTemplate.postForEntity(userListUrl, requestEntity, String.class);

                JSONObject json = JSONObject.parseObject(response.getBody());
                if (json.getInteger("code") == 200) {
                    JSONObject content = json.getJSONObject("content");
                    JSONArray userData = content.getJSONArray("data");

                    for (int i = 0; i < userData.size(); i++) {
                        JSONObject user = userData.getJSONObject(i);
                        String devAddress = user.getString("dev_address");

                        if (devAddress != null && !devAddress.isEmpty()) {
                            Map<String, Object> userMap = user.toJavaObject(Map.class);
                            userMap.put("is_village_master", isVillageMaster);

                            usersHashData.computeIfAbsent(devAddress, k -> new ArrayList<>()).add(userMap);
                        }
                    }
                }
            }

            if (!hashData.isEmpty()) {
                redisTemplate.opsForHash().putAll(WELL_VILLAGE_CACHE_KEY, hashData);
                redisTemplate.expire(WELL_VILLAGE_CACHE_KEY, 1, TimeUnit.DAYS);

                String devicesCacheKey = "ys_revenue:well_village:devices";
                redisTemplate.opsForHash().putAll(devicesCacheKey, devicesHashData);
                redisTemplate.expire(devicesCacheKey, 1, TimeUnit.DAYS);

                String addressesCacheKey = "ys_revenue:well_village:addresses";
                redisTemplate.opsForHash().putAll(addressesCacheKey, addressesHashData);
                redisTemplate.expire(addressesCacheKey, 1, TimeUnit.DAYS);

                String usersCacheKey = "ys_revenue:well_village:users";
                redisTemplate.opsForHash().putAll(usersCacheKey, usersHashData);
                redisTemplate.expire(usersCacheKey, 1, TimeUnit.DAYS);

                String totalCountCacheKey = "pipe_network_asset:household_meter_count";
                redisTemplate.opsForValue().set(totalCountCacheKey, String.valueOf(totalDeviceCount), 1, TimeUnit.DAYS);

                log.info("农村表井缓存构建完成，共 {} 个address，设备总数 {}", usersHashData.size(), totalDeviceCount);
            } else {
                log.warn("农村表井项目数据为空，本次未写入缓存");
            }
        } catch (Exception e) {
            log.error("农村表井数据统计失败", e);
        }
    }

    private String resolveYsToken() {
        String ysToken = "";
        Optional<Object> ysTokenObject = Optional.ofNullable(redisTemplate.opsForValue().get(YsRevenueDict.YS_TOKEN));
        if (ysTokenObject.isPresent()) {
            ysToken = ysTokenObject.get().toString();
        }
        if (StringUtils.isEmpty(ysToken)) {
            ysToken = ysLoginServce.loginGetToken();
        }
        return ysToken;
    }



    /**
     * 查询用户图表数据
     */
    @Operation(summary="GIS一张图-查询用户图表数据")
    @GetMapping("/selectUserChart")
    public Result<Map<String, Object>> selectUserChart(@RequestParam String tableNum, @RequestParam String adCode){
        try {
            // 构建缓存key
            String cacheKey = "ys_revenue:user_chart:" + tableNum + ":" + adCode;
            
            // 检查缓存
            if (redisTemplate.hasKey(cacheKey)) {
                Map<String, Object> cachedData = redisTemplate.opsForHash().entries(cacheKey);
                Map<String, Object> result = new HashMap<>();
                result.putAll((Map<String, Object>) cachedData);
                log.info("从缓存获取用户图表数据，tableNum: {}, adCode: {}", tableNum, adCode);
                return Result.ok(result);
            }
            
            // 获取token
            String ysToken = "";
            Optional<Object> ysTokenObject = Optional.ofNullable(redisTemplate.opsForValue().get(YsRevenueDict.YS_TOKEN));
            if (ysTokenObject.isPresent()) {
                ysToken = ysTokenObject.get().toString();
            }
            if (StringUtils.isEmpty(ysToken)){
                ysToken = ysLoginServce.loginGetToken();
            }

            String url = loginUrl + "/api/water/diagram/user/chart/";

            RestTemplate restTemplate = new RestTemplate();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", ysToken);

            // 准备请求参数
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("table_num", tableNum);
            requestBody.put("ad_code", adCode);

            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(
                    url,
                    requestEntity,
                    String.class
            );

            JSONObject json = JSONObject.parseObject(response.getBody());
            log.info("用户图表数据返回值-----"+json.toJSONString());
            
            // 存储到缓存
            if (json.getInteger("code") == 200) {
                Map<String, Object> content = json.getObject("content", Map.class);
                if (content != null && !content.isEmpty()) {
                    redisTemplate.opsForHash().putAll(cacheKey, content);
                    redisTemplate.expire(cacheKey, 1, TimeUnit.DAYS);
                    log.info("用户图表数据已缓存，tableNum: {}, adCode: {}", tableNum, adCode);
                    return Result.ok(content);
                }
            }
            
            return Result.error("获取用户图表数据失败");
            
        } catch (Exception e) {
            log.error("查询用户图表数据失败，tableNum: {}, adCode: {}", tableNum, adCode, e);
            return Result.error("查询用户图表数据失败: " + e.getMessage());
        }
    }

    /**
     * 查询收费用户数据
     */
    @Operation(summary="GIS一张图-根据projectId和adCode获取用户数据")
    @GetMapping("/selectWellVillageUsers")
    public Result<Map<String, Object>> selectWellVillageUsers(@RequestParam Integer projectId, @RequestParam String adCode){
        try {
            // 构建缓存key
            String cacheKey = "ys_revenue:wy_user:" + projectId + ":" + adCode;
            
            // 检查缓存
            if (redisTemplate.hasKey(cacheKey)) {
                Map<String, Object> cachedData = redisTemplate.opsForHash().entries(cacheKey);
                Map<String, Object> result = new HashMap<>();
                result.putAll((Map<String, Object>) cachedData);
                log.info("从缓存获取用户数据，projectId: {}, adCode: {}", projectId, adCode);
                return Result.ok(result);
            }
            
            // 获取token
            String ysToken = "";
            Optional<Object> ysTokenObject = Optional.ofNullable(redisTemplate.opsForValue().get(YsRevenueDict.YS_TOKEN));
            if (ysTokenObject.isPresent()) {
                ysToken = ysTokenObject.get().toString();
            }
            if (StringUtils.isEmpty(ysToken)){
                ysToken = ysLoginServce.loginGetToken();
            }

            String url = loginUrl + "/api/water/diagram/user/";

            RestTemplate restTemplate = new RestTemplate();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", ysToken);

            // 准备请求参数
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("project_id", projectId);
            requestBody.put("ad_code", adCode);

            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(
                    url,
                    requestEntity,
                    String.class
            );

            JSONObject json = JSONObject.parseObject(response.getBody());
            log.info("收费数据返回值-----"+json.toJSONString());
            
            // 存储到缓存
            if (json.getInteger("code") == 200) {
                Map<String, Object> content = json.getObject("content", Map.class);
                if (content != null && !content.isEmpty()) {
                    redisTemplate.opsForHash().putAll(cacheKey, content);
                    redisTemplate.expire(cacheKey, 1, TimeUnit.DAYS);
                    log.info("用户数据已缓存，projectId: {}, adCode: {}", projectId, adCode);
                    return Result.ok(content);
                }
            }
            
            return Result.error("获取用户数据失败");
            
        } catch (Exception e) {
            log.error("查询用户数据失败，projectId: {}, adCode: {}", projectId, adCode, e);
            return Result.error("查询用户数据失败: " + e.getMessage());
        }
    }

    /**
     * 获取设备total_flow聚合值
     */
    @Operation(summary="GIS一张图-获取设备total_flow聚合值")
    @GetMapping("/getDeviceTotalFlow")
    public Result<JSONArray> getDeviceTotalFlow(
            @RequestParam String deviceId,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false, defaultValue = "AVG") String aggType) {
        try {
            // 构建聚合请求
            CommonAggRequest aggRequest = new CommonAggRequest();
            
            // 设置聚合列
            List<DevicePropertyAggregation> columns = new ArrayList<>();
            DevicePropertyAggregation propertyAgg = new DevicePropertyAggregation();
            propertyAgg.setProperty("total_flow");
            propertyAgg.setAlias("total_flow");
            
            // 根据传入的聚合类型设置聚合方式
            Aggregation aggregation;
            try {
                aggregation = Aggregation.valueOf(aggType.toUpperCase());
            } catch (IllegalArgumentException e) {
                aggregation = Aggregation.AVG; // 默认使用AVG
            }
            propertyAgg.setAgg(aggregation);
            columns.add(propertyAgg);
            aggRequest.setColumns(columns);
            
            // 设置查询条件
            AggregationRequest query = new AggregationRequest();
            
            // 如果没有传入时间参数，默认查询最近一个月
            if (from == null || from.isEmpty()) {
                from = "now-1M";
            }
            if (to == null || to.isEmpty()) {
                to = "now";
            }
            
            query.setFrom(from);
            query.setTo(to);
            aggRequest.setQuery(query);
            
            // 调用设备服务获取聚合数据
            com.alibaba.fastjson.JSONArray rawResult = deviceService.getAggPropertiesById(deviceId, aggRequest);
            
            // 处理数据：计算相邻两天的差值，并移除最后一天
            JSONArray processedResult = processTotalFlowData(rawResult);
            
            log.info("获取设备 {} 的 total_flow 聚合值成功，时间范围: {} 到 {}，聚合类型: {}，处理后的数据条数: {}", 
                    deviceId, from, to, aggType, processedResult != null ? processedResult.size() : 0);
            return Result.ok(processedResult);
            
        } catch (Exception e) {
            log.error("获取设备total_flow聚合值失败，deviceId: {}", deviceId, e);
            return Result.error("获取设备total_flow聚合值失败: " + e.getMessage());
        }
    }

    /**
     * 处理total_flow数据：计算相邻两天的差值，并移除最后一天
     * @param rawData 原始数据数组
     * @return 处理后的数据数组
     */
    private JSONArray processTotalFlowData(com.alibaba.fastjson.JSONArray rawData) {
        if (rawData == null || rawData.isEmpty()) {
            return new JSONArray();
        }

        // 1. 转换为List，保留所有有time字段的数据（不管total_flow是否有值），同时按时间排序
        List<com.alibaba.fastjson.JSONObject> dataList = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        for (int i = 0; i < rawData.size(); i++) {
            com.alibaba.fastjson.JSONObject item = rawData.getJSONObject(i);
            if (item != null && item.containsKey("time")) {
                dataList.add(item);
            }
        }

        // 2. 按时间从旧到新排序
        dataList.sort((a, b) -> {
            String timeA = a.getString("time");
            String timeB = b.getString("time");
            if (timeA == null || timeB == null) {
                return 0;
            }
            try {
                LocalDate dateA = LocalDate.parse(timeA, formatter);
                LocalDate dateB = LocalDate.parse(timeB, formatter);
                return dateA.compareTo(dateB);
            } catch (Exception e) {
                return timeA.compareTo(timeB);
            }
        });

        // 3. 如果数据少于2条，无法计算差值，返回空数组
        if (dataList.size() < 2) {
            return new JSONArray();
        }

        // 4. 计算相邻两天的差值，并移除最后一天
        // 对于每一天，往前找最近的有值的那一天来计算差值
        JSONArray result = new JSONArray();
        
        for (int i = 1; i < dataList.size(); i++) {
            com.alibaba.fastjson.JSONObject current = dataList.get(i);
            Object currentFlowObj = current.get("total_flow");
            double diff = 0.0;

            // 如果当天无值，差值就是0
            if (currentFlowObj == null) {
                JSONObject resultItem = new JSONObject();
                resultItem.put("time", current.getString("time"));
                resultItem.put("total_flow", 0.0);
                result.add(resultItem);
                continue;
            }

            try {
                double currentFlow = Double.parseDouble(currentFlowObj.toString());
                double previousFlow = 0.0;
                boolean foundPrevious = false;

                // 往前查找最近的有值的那一天
                for (int j = i - 1; j >= 0; j--) {
                    com.alibaba.fastjson.JSONObject previous = dataList.get(j);
                    Object previousFlowObj = previous.get("total_flow");
                    
                    if (previousFlowObj != null) {
                        try {
                            previousFlow = Double.parseDouble(previousFlowObj.toString());
                            foundPrevious = true;
                            break; // 找到最近的有值的一天，退出循环
                        } catch (NumberFormatException e) {
                            // 继续往前找
                            continue;
                        }
                    }
                }

                // 计算差值：如果找到了前值，计算差值；如果没找到前值，差值就是0
                diff = foundPrevious ? (currentFlow - previousFlow) : 0.0;

                // 创建新的结果对象
                JSONObject resultItem = new JSONObject();
                resultItem.put("time", current.getString("time"));
                resultItem.put("total_flow", BigDecimal.valueOf(diff).setScale(2, RoundingMode.HALF_UP).doubleValue());
                
                result.add(resultItem);
            } catch (NumberFormatException e) {
                // 如果解析失败，差值也是0
                JSONObject resultItem = new JSONObject();
                resultItem.put("time", current.getString("time"));
                resultItem.put("total_flow", 0.0);
                result.add(resultItem);
                log.warn("无法解析total_flow数值，差值设为0: {}", current);
            }
        }

        return result;
    }
}

