package org.htzh.module.alarm.common;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class State{
    private String text;
    private String value;
    
    public State() {}
    
    /**
     * JSON反序列化用的构造方法
     */
    @JsonCreator
    public State(@JsonProperty("text") String text, @JsonProperty("value") String value) {
        this.text = text;
        this.value = value;
    }
}