package org.jeecg.modules.weather.controller;

import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.weather.entity.WeatherInfo;
import org.jeecg.modules.weather.service.IWeatherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 天气信息控制器
 */
@Slf4j
@RestController
@RequestMapping("/weather")
public class WeatherController {

    @Autowired
    private IWeatherService weatherService;

    /**
     * 获取指定城市的天气信息
     *
     * @param city 城市名称
     * @return 天气信息
     */
    @GetMapping("/info")
    public Result<WeatherInfo> getWeatherInfo(@RequestParam String city) {
        try {
            WeatherInfo weatherInfo = weatherService.getWeatherInfoByCity(city);
            if (weatherInfo != null) {
                return Result.OK("获取天气信息成功", weatherInfo);
            } else {
                return Result.error("未找到该城市的天气信息或暂不支持该城市");
            }
        } catch (Exception e) {
            log.error("获取天气信息异常，城市: " + city, e);
            return Result.error("获取天气信息失败: " + e.getMessage());
        }
    }
}