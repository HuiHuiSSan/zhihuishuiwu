package org.htzh.module.alarm.common;

import com.alibaba.fastjson.JSONObject;

import java.lang.reflect.ParameterizedType;
import java.util.Date;
import java.util.function.Consumer;


//因为实体类有嵌套属性，且spring和hsweb框架因fastjson版本等不兼容问题，无法直接转换，因此创建该类用于专门转换实体类格式
public class ParseAlarmEntity {
    // 通用方法：安全设置字段值
    public static <T> void setIfPresent(Consumer<T> setter, JSONObject json, String key) {
        if (json.containsKey(key)) {
            Object value = json.get(key);

            // 特殊处理时间戳字段
            if (isTimestampField(key) && value != null) {
                Date dateValue = convertTimestamp(value);
                if (dateValue != null) {
                    setter.accept((T) dateValue);
                    return; // 处理完成后直接返回
                }
            }

            // 原有处理逻辑
            if (value != null) {
                try {
                    if (value instanceof JSONObject) {
                        // 获取目标类型
                        Class<T> targetClass = (Class<T>) ((ParameterizedType) setter.getClass()
                                .getGenericInterfaces()[0])
                                .getActualTypeArguments()[0];
                        setter.accept(json.getObject(key, targetClass));
                    } else {
                        setter.accept((T) value);
                    }
                } catch (Exception e) {
                    // 类型转换失败时跳过
                }
            }
        }
    }


    // 判断是否为时间戳字段（根据字段名）
    private static boolean isTimestampField(String key) {
        return "alarmTime".equals(key) ||
                "lastAlarmTime".equals(key);
    }

    // 时间戳转换方法（处理秒/毫秒）
    private static Date convertTimestamp(Object value) {
        if (value == null) return null;

        try {
            String timestampStr = String.valueOf(value).trim();
            long timestamp = Long.parseLong(timestampStr);

            // 根据长度判断时间戳单位
            if (timestampStr.length() == 10) {      // 秒级
                return new Date(timestamp * 1000);
            } else if (timestampStr.length() == 13) { // 毫秒级
                return new Date(timestamp);
            } else {
                throw new IllegalArgumentException("Invalid timestamp length");
            }
        } catch (Exception e) {
            // 转换失败时返回null（或根据需求处理）
            return null;
        }
    }
}
