package org.htzh.common.jetlinks.iot.constants.asset;

import lombok.Generated;
import org.htzh.common.jetlinks.iot.entity.asset.AssetTypes;
import org.htzh.common.jetlinks.iot.service.asset.UndefinedAssetType;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 资产类型定义
 *
 * @author zhouhao
 * @see AssetTypes
 * @since 1.3
 */
@Generated
public interface AssetType {

    /**
     * @return 类型ID
     */
    String getId();

    /**
     * @return 类型名称
     */
    String getName();

    /**
     * @return 别名
     */
    default Collection<String> getAlias() {
        return Collections.emptySet();
    }

    default boolean isSameType(String type) {
        return Objects.equals(getId(), type) || getAlias().contains(type);
    }

    /**
     * @return 资产类型支持的权限定义
     */
    List<AssetPermission> getPermissions();

    /**
     * 根据mask来获取权限定义
     *
     * @param mask mask值
     * @return 权限
     */
    List<AssetPermission> getPermissions(long mask);

    /**
     * 判断mask中是否包含指定的权限
     *
     * @param mask        mask
     * @param permissions 权限
     * @return 是否有权限
     */
    boolean hasPermission(long mask, AssetPermission[] permissions);

    /**
     * 根据指定的权限列表来创建表示对应权限的mask值
     *
     * @param permissions 权限列表
     * @return mask值
     */
    long createPermission(AssetPermission[] permissions);

    /**
     * 根据指定的权限列表来创建表示对应权限的mask值
     *
     * @param permissions 权限列表
     * @return mask值
     */
    default long createPermission(Collection<AssetPermission> permissions) {
        return createPermission(permissions.toArray(new AssetPermission[0]));
    }

    /**
     * @return 创建全部权限的mask值
     */
    long createAllPermission();

    /**
     * 根据权限标识获取权限定义信息
     *
     * @param value 权限标识列表
     * @return 权限定义信息
     */
    List<AssetPermission> getPermissions(Collection<String> value);

    /**
     * 获取资产实体类型
     *
     * @return 资产实体类型
     */
    default Class<?> getAssetEntityType() {
        return null;
    }

    /**
     * 使用指定的资产类型ID来获取资产类型,如果资产类型不存在则创建一个{@link UndefinedAssetType},
     * 注意: {@link UndefinedAssetType}只定义了通用的权限信息.
     *
     * @param id 资产类型ID
     * @return AssetType
     */
    static AssetType of(String id) {
        return AssetTypes.lookup(id).orElseGet(() -> UndefinedAssetType.of(id));
    }

    /**
     * @return 资产关联的的功能权限ID
     */
    default List<String> getResourceId() {
        return Collections.emptyList();
    }
}
