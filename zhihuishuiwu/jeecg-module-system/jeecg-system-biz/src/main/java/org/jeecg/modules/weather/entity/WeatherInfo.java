package org.jeecg.modules.weather.entity;

import lombok.Data;
import java.util.List;

/**
 * 天气信息实体类
 */
@Data
public class WeatherInfo {

    /**
     * 城市信息
     */
    private CityInfo cityInfo;

    /**
     * 天气数据
     */
    private WeatherData data;

    @Data
    public static class CityInfo {
        /**
         * 城市名称
         */
        private String city;

        /**
         * 城市ID
         */
        private String citykey;

        /**
         * 上级城市（如省份或地级市）
         */
        private String parent;

        /**
         * 更新时间
         */
        private String updateTime;
    }

    @Data
    public static class WeatherData {
        /**
         * 湿度
         */
        private String shidu;

        /**
         * PM2.5
         */
        private Double pm25;

        /**
         * PM10
         */
        private Double pm10;

        /**
         * 空气质量
         */
        private String quality;

        /**
         * 温度
         */
        private String wendu;

        /**
         * 感冒指数
         */
        private String ganmao;

        /**
         * 天气预报
         */
        private List<Forecast> forecast;
    }

    @Data
    public static class Forecast {
        /**
         * 日期
         */
        private String date;

        /**
         * 最高温度
         */
        private String high;

        /**
         * 最低温度
         */
        private String low;

        /**
         * 日期（年月日）
         */
        private String ymd;

        /**
         * 星期
         */
        private String week;

        /**
         * 日出时间
         */
        private String sunrise;

        /**
         * 日落时间
         */
        private String sunset;

        /**
         * 空气质量指数
         */
        private Double aqi;

        /**
         * 风向
         */
        private String fx;

        /**
         * 风力等级
         */
        private String fl;

        /**
         * 天气类型
         */
        private String type;

        /**
         * 天气提示
         */
        private String notice;
    }
}