package org.htzh.common.jetlinks.iot.entity.rule;

import com.google.common.collect.Lists;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.*;


/**
 * @author gyl
 * @since 2.0
 */
@Getter
@Setter
@Slf4j
public class CollectorTrigger implements Serializable {

    private Operator operator;

    private CollectorConfig.PointSelectInfo pointSelectInfo;

    @Schema(description = "[operator]为[read,write]时不能为空")
    private TimerSpec timer;

    @Schema(description = "[operator]为[read,write]时不能为空")
    private CollectorConfig collectorConfig;

    private List<SourceType> source = Lists.newArrayList(SourceType.interval, SourceType.subscribe);



    @AllArgsConstructor
    public enum Operator {
        read,
        write,
        sub
    }

    /**
     */
    @AllArgsConstructor
    public enum SourceType {
        manual,
        interval,
        subscribe
    }



    private String createFromTable() {
        if (operator == Operator.sub) {
            String topic = "/collector/*/" + pointSelectInfo.getCollectorId() + "/data";
            return "\"" + topic + "\"";
        } else {
            return "dual";
        }
    }

    private String createSelectColumn(String column) {
        if (!column.contains(".")) {
            return null;
        }
        String[] arr = column.split("[.]");
        //collector.pointId.recent
        if ("collector".equals(arr[0])) {
            try {
                DeviceOperation.PropertyValueType valueType = DeviceOperation.PropertyValueType.valueOf(arr[arr.length - 1]);
                String pointId = arr[1];
                switch (valueType) {
                    case current:
                        return "this['parseData." + pointId + "']";
                    case recent:
                        return "coalesce(this['parseData." + pointId + "']" + ",collector.point.recent(collectorId,'" + pointId + "',timestamp))";
                    case last:
                        return "collector.point.recent(collectorId,'" + pointId + "',timestamp)";
                    case lastTime:
                        return "collector.point_time.recent(collectorId,'" + pointId + "',timestamp)";
                }
            } catch (IllegalArgumentException ignore) {

            }
        }
        return "this['" + String.join(".", Arrays.copyOfRange(arr, 1, arr.length)) + "']";
    }




}
