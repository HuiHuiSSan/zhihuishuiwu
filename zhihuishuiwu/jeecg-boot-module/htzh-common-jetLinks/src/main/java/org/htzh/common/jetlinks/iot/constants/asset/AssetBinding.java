package org.htzh.common.jetlinks.iot.constants.asset;

import lombok.Generated;
import org.htzh.common.jetlinks.common.constants.DimensionType;
import org.htzh.common.jetlinks.iot.entity.asset.SimpleAssetBinding;

import javax.annotation.Nonnull;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 资产绑定信息，和某个维度(租户，机构，用户)进行了绑定的资产
 *
 * @author zhouhao
 * @since 1.11
 */
@Generated
public interface AssetBinding {

    /**
     * @return 绑定目标类型，例如：机构
     */
    @Nonnull
    DimensionType getTargetType();

    /**
     * @return 绑定目标ID，例如：机构ID
     */
    @Nonnull
    String getTargetId();

    /**
     * @return 资产信息
     */
    @Nonnull
    AssetType getAssetType();

    @Nonnull
    String getAssetId();

    /**
     * @return 已授权的值, 通常为权限的mask值
     * @see //EnumDict#toMask(EnumDict[])
     */
    long getPermissionValue();

    /**
     * 获取此资产分配的权限
     *
     * @return 权限列表
     */
    default List<AssetPermission> getPermissions() {
        return getAssetType().getPermissions(getPermissionValue());
    }

    /**
     * 判断当前绑定是否有权限
     *
     * @param permission 权限列表
     * @return 是否有权限
     */
    default boolean hasPermission(AssetPermission... permission) {
        return AssetRelation.owner.equals(getRelation())
            || permission.length == 0
            || getAssetType().hasPermission(getPermissionValue(), permission);
    }

    /**
     * 资产与绑定目标的关系
     *
     * @return 绑定关系
     */
    default String getRelation() {
        return null;
    }

    default AssetBinding merge(AssetBinding binding) {
        SimpleAssetBinding newBinding = new SimpleAssetBinding(getTargetType(), getTargetId(), getAssetType(), getAssetId(), getPermissionValue(), getRelation());
        Set<AssetPermission> permissions = new HashSet<>();
        permissions.addAll(getPermissions());
        permissions.addAll(binding.getPermissions());
        newBinding.setPermissionValue(getAssetType().createPermission(permissions.toArray(new AssetPermission[0])));
        return newBinding;
    }
}
