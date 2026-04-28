package org.htzh.common.jetlinks.iot.service.asset;

import lombok.AllArgsConstructor;
import lombok.Generated;
import lombok.Getter;
import org.htzh.common.jetlinks.iot.constants.asset.AssetPermission;
import org.htzh.common.jetlinks.iot.constants.asset.AssetType;
import org.htzh.common.jetlinks.iot.enums.asset.CrudAssetPermission;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@AllArgsConstructor(staticName = "of")
@Getter
@Generated
public class UndefinedAssetType implements AssetType {
    private String id;

    @Override
    public String getName() {
        return id;
    }

    @Override
    public List<AssetPermission> getPermissions() {
        return Arrays.asList(CrudAssetPermission.values());
    }

    @Override
    public List<AssetPermission> getPermissions(long value) {
//        return EnumDict.getByMask(this::getPermissions, value);
        return null;
    }

    @Override
    public boolean hasPermission(long value, AssetPermission[] permissions) {
//        return EnumDict.maskIn(value, permissions);
        return false;

    }

    @Override
    public long createPermission(AssetPermission[] permissions) {

//        return EnumDict.toMask(permissions);
        return Long.parseLong(null);
    }

    @Override
    public long createAllPermission() {
        return createPermission(CrudAssetPermission.values());
    }

    @Override
    public List<AssetPermission> getPermissions(Collection<String> value) {
        return getPermissions()
            .stream()
            .filter(per->value.contains(per.getValue()))
            .collect(Collectors.toList());
    }
}
