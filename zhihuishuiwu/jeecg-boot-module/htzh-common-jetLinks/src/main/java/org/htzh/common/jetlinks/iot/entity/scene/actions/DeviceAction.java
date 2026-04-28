package org.htzh.common.jetlinks.iot.entity.scene.actions;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
public class DeviceAction {
    @Schema(description = "产品ID")
    private String productId;

    /**

     */
    @Schema(description = "设备指令")
    private Map<String, Object> message;

}