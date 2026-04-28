package org.htzh.common.jetlinks.iot.constants.asset;

import org.apache.commons.collections4.MapUtils;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

/**
 * 资产信息，对应一条实际的数据
 *
 * @author zhouhao
 * @since 1.5
 */
public interface Asset {

    /**
     * 用于标识资产的创建者
     *
     * @see Asset#getOption(String)
     */
    String OPTION_CREATOR_ID = "creatorId";

    /**
     * @return 资产ID
     */
    String getId();

    /**
     * @return 资产名称
     */
    String getName();

    /**
     * @return 资产类型
     */
    AssetType getType();

    default Map<String, Object> getOptions() {
        return Collections.emptyMap();
    }

    default Optional<Object> getOption(String key) {
        if (MapUtils.isEmpty(getOptions())) {
            return Optional.empty();
        }
        return Optional.ofNullable(getOptions().get(key));
    }
}
