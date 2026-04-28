package org.htzh.common.jetlinks.iot.entity.rule;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * @author gyl
 * @since 2.0
 */
@Getter
@Setter
public class CollectorConfig {
    private List<PointSelectInfo> pointSelectInfos;
    private String stateOperator = "justRunningPoint";
    private Type handlerType;
    private String collectorName;


    @Getter
    @Setter
    public static class PointSelectInfo {
        private String collectorId;
        private String collectorName;
        private List<String> pointIds;
    }


    public enum Type {
        read, write
    }

    public Map<String, List<String>> structurePointSelectInfos() {
        return this
            .getPointSelectInfos()
            .stream()
            .collect(Collectors.toMap(PointSelectInfo::getCollectorId, PointSelectInfo::getPointIds));
    }



}
