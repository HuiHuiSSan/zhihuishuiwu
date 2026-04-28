package org.jeecg.modules.weather.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.weather.entity.WeatherInfo;
import org.jeecg.modules.weather.service.IWeatherService;
import org.jeecg.modules.weather.util.WeatherUtil;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.PostConstruct;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Scanner;

/**
 * 天气信息服务实现类
 */
@Slf4j
@Service
public class WeatherServiceImpl implements IWeatherService {

    // 城市ID映射表
    private static final Map<String, String> CITY_ID_MAP = new HashMap<>();

    /**
     * 初始化城市ID映射表
     */
    @PostConstruct
    public void initCityIdMap() {
        try {
            ClassPathResource resource = new ClassPathResource("city-id-map.json");
            InputStream inputStream = resource.getInputStream();
            Scanner scanner = new Scanner(inputStream).useDelimiter("\\A");
            String jsonString = scanner.hasNext() ? scanner.next() : "";
            
            JSONObject jsonObject = JSONObject.parseObject(jsonString);
            JSONObject cities = jsonObject.getJSONObject("cities");
            
            for (Map.Entry<String, Object> entry : cities.entrySet()) {
                CITY_ID_MAP.put(entry.getKey(), (String) entry.getValue());
            }
            
            log.info("成功加载 {} 个城市ID映射", CITY_ID_MAP.size());
        } catch (Exception e) {
            log.error("初始化城市ID映射表失败", e);
        }
    }

    @Override
    public WeatherInfo getWeatherInfoByCity(String city) {
        try {
            // 获取城市ID
            String cityId = CITY_ID_MAP.get(city);
            if (cityId == null) {
                log.warn("暂不支持该城市天气查询: {}", city);
                return null;
            }
            
            // 调用工具类获取天气数据
            String weatherData = WeatherUtil.getWeatherInfoByCityId(cityId);
            
            if (!StringUtils.hasText(weatherData)) {
                log.warn("获取天气数据为空，城市: {}", city);
                return null;
            }
            
            // 解析天气数据
            JSONObject jsonObject = JSONObject.parseObject(weatherData);
            Integer status = jsonObject.getInteger("status");
            
            if (status == null || status != 200) {
                log.warn("获取天气数据失败，错误代码: {}，城市: {}", status, city);
                return null;
            }
            
            WeatherInfo weatherInfo = new WeatherInfo();
            
            // 解析城市信息
            JSONObject cityInfoJson = jsonObject.getJSONObject("cityInfo");
            if (cityInfoJson != null) {
                WeatherInfo.CityInfo cityInfo = new WeatherInfo.CityInfo();
                cityInfo.setCity(cityInfoJson.getString("city"));
                cityInfo.setCitykey(cityInfoJson.getString("citykey"));
                cityInfo.setParent(cityInfoJson.getString("parent"));
                cityInfo.setUpdateTime(cityInfoJson.getString("updateTime"));
                weatherInfo.setCityInfo(cityInfo);
            }
            
            // 解析天气数据
            JSONObject dataJson = jsonObject.getJSONObject("data");
            if (dataJson != null) {
                WeatherInfo.WeatherData weatherDataObj = new WeatherInfo.WeatherData();
                weatherDataObj.setShidu(dataJson.getString("shidu"));
                weatherDataObj.setPm25(dataJson.getDouble("pm25"));
                weatherDataObj.setPm10(dataJson.getDouble("pm10"));
                weatherDataObj.setQuality(dataJson.getString("quality"));
                weatherDataObj.setWendu(dataJson.getString("wendu"));
                weatherDataObj.setGanmao(dataJson.getString("ganmao"));
                
                // 解析天气预报
                JSONArray forecastArray = dataJson.getJSONArray("forecast");
                if (forecastArray != null && !forecastArray.isEmpty()) {
                    List<WeatherInfo.Forecast> forecastList = new ArrayList<>();
                    for (int i = 0; i < forecastArray.size(); i++) {
                        JSONObject forecastJson = forecastArray.getJSONObject(i);
                        WeatherInfo.Forecast forecast = new WeatherInfo.Forecast();
                        forecast.setDate(forecastJson.getString("date"));
                        forecast.setHigh(forecastJson.getString("high"));
                        forecast.setLow(forecastJson.getString("low"));
                        forecast.setYmd(forecastJson.getString("ymd"));
                        forecast.setWeek(forecastJson.getString("week"));
                        forecast.setSunrise(forecastJson.getString("sunrise"));
                        forecast.setSunset(forecastJson.getString("sunset"));
                        forecast.setAqi(forecastJson.getDouble("aqi"));
                        forecast.setFx(forecastJson.getString("fx"));
                        forecast.setFl(forecastJson.getString("fl"));
                        forecast.setType(forecastJson.getString("type"));
                        forecast.setNotice(forecastJson.getString("notice"));
                        forecastList.add(forecast);
                    }
                    weatherDataObj.setForecast(forecastList);
                }
                
                weatherInfo.setData(weatherDataObj);
            }
            
            return weatherInfo;
        } catch (Exception e) {
            log.error("获取天气信息失败，城市: " + city, e);
            return null;
        }
    }
}