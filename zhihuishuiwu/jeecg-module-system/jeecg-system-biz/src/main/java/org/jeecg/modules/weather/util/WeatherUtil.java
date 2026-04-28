package org.jeecg.modules.weather.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * 天气工具类
 */
@Slf4j
public class WeatherUtil {

    /**
     * 发送HTTP请求获取天气数据
     *
     * @param url     请求地址
     * @param params  请求参数
     * @return 响应内容
     */
    public static String getWeatherData(String url, Map<String, Object> params) {
        try {
            RestTemplate restTemplate = new RestTemplate();
            
            // 构建带参数的URL
            StringBuilder fullUrl = new StringBuilder(url);
            if (params != null && !params.isEmpty()) {
                fullUrl.append("?");
                for (Map.Entry<String, Object> entry : params.entrySet()) {
                    if (fullUrl.charAt(fullUrl.length() - 1) != '?') {
                        fullUrl.append("&");
                    }
                    fullUrl.append(entry.getKey()).append("=").append(entry.getValue());
                }
            }
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<String> entity = new HttpEntity<>(headers);
            
            ResponseEntity<String> response = restTemplate.exchange(
                    fullUrl.toString(),
                    HttpMethod.GET,
                    entity,
                    String.class
            );
            
            return response.getBody();
        } catch (Exception e) {
            log.error("获取天气数据异常: ", e);
            return null;
        }
    }

    /**
     * 根据城市ID获取天气信息（使用免费天气API）
     *
     * @param cityId 城市ID
     * @return 天气数据JSON字符串
     */
    public static String getWeatherInfoByCityId(String cityId) {
        // 使用免费天气API获取实时天气
        String url = "http://t.weather.itboy.net/api/weather/city/" + cityId;
        
        Map<String, Object> params = new HashMap<>();
        return getWeatherData(url, params);
    }
}