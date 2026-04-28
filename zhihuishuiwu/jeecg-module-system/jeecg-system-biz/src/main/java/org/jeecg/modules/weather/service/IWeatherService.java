package org.jeecg.modules.weather.service;

import org.jeecg.modules.weather.entity.WeatherInfo;

/**
 * 天气信息服务接口
 */
public interface IWeatherService {

    /**
     * 根据城市名称获取天气信息
     *
     * @param city 城市名称
     * @return 天气信息
     */
    WeatherInfo getWeatherInfoByCity(String city);
}