package org.htzh.common.jetlinks.common.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.util.Assert;

import java.util.List;

/**
 * 聚合的搜索条件类
 */

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CommonAggRequest {
    private List<DevicePropertyAggregation> columns;

    private AggregationRequest query;

    public void validate() {
        Assert.notNull(columns, "columns can not be null");
        Assert.notNull(query, "query can not be null");
        Assert.notEmpty(columns, "columns can not be empty");
    }


}