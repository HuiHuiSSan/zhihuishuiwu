package org.htzh.common.jetlinks.iot.constants.asset;

import reactor.core.publisher.Flux;

import java.util.Collection;
import java.util.List;

public interface AssetSupplier {

    List<? extends AssetType> getTypes();

    Flux<? extends Asset> getAssets(AssetType type, Collection<?> assetId);

}
