package org.htzh.common.jetlinks.iot.entity.asset;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.htzh.common.jetlinks.common.constants.DimensionType;
import org.htzh.common.jetlinks.iot.constants.asset.AssetBinding;
import org.htzh.common.jetlinks.iot.constants.asset.AssetType;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SimpleAssetBinding implements AssetBinding {
    private DimensionType targetType;

    private String targetId;

    private AssetType assetType;

    private String assetId;

    private long permissionValue;

    private String relation;
}
