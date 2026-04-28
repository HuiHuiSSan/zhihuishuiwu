package org.htzh.common.jetlinks.iot.entity.asset;

import lombok.Generated;
import org.apache.commons.collections4.CollectionUtils;
import org.htzh.common.jetlinks.common.spi.Provider;
import org.htzh.common.jetlinks.iot.constants.asset.AssetSupplier;
import org.htzh.common.jetlinks.iot.constants.asset.AssetType;
import reactor.core.Disposable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Generated
public class AssetTypes {

    private static final Provider<AssetType> assetTypes = Provider.create(AssetType.class);

    private static final Provider<AssetSupplier> suppliers = Provider.create(AssetSupplier.class);

    private static final Map<String, String> assetTypeAlias = new ConcurrentHashMap<>();

    public static Disposable hookAssetType(Provider.Hook<AssetType> hook) {
        return assetTypes.addHook(hook);
    }

    public static Disposable registerType(AssetType type) {
        return assetTypes.register(type.getId(), type);
    }

    public static Disposable register(AssetSupplier supplier) {
        for (AssetType type : supplier.getTypes()) {
            if (CollectionUtils.isNotEmpty(type.getAlias())) {
                for (String alias : type.getAlias()) {
                    assetTypeAlias.put(alias, type.getId());
                }
            }
            suppliers.register(type.getId(), supplier);
            assetTypes.register(type.getId(), type);
        }

        return () -> {
            for (AssetType type : supplier.getTypes()) {
                assetTypes.unregister(type.getId(), type);
                suppliers.unregister(type.getId(), supplier);
            }
        };
    }

    public static void registerTypeIfAbsent(AssetType type) {
        assetTypes.registerIfAbsent(type.getId(), type);
        if (CollectionUtils.isNotEmpty(type.getAlias())) {
            for (String alias : type.getAlias()) {
                assetTypeAlias.put(alias, type.getId());
            }
        }
    }

    public static AssetSupplier getAssetSupplier(String typeId) {
        return suppliers.get(typeId).orElse(null);
    }

    public static Optional<AssetType> lookup(String type) {
        Optional<AssetType> optional = assetTypes.get(type);
        if (optional.isPresent()) {
            return optional;
        }
        type = assetTypeAlias.get(type);
        if (type == null) {
            return Optional.empty();
        }
        return assetTypes.get(type);
    }

    public static List<AssetType> getAllTypes() {
        return new ArrayList<>(assetTypes.getAll());
    }

}
