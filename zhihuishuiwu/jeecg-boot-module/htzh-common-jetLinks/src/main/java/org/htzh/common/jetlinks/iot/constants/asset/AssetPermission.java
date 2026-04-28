package org.htzh.common.jetlinks.iot.constants.asset;


import java.util.stream.Stream;

/**
 * 资产权限,单个资产的权限不能超过64个.
 * 建议使用枚举实现此接口
 *
 * @author zhouhao
 * @since 1.2
 */
public interface AssetPermission{


    /**
     * 合并权限
     *
     * @param permissions 权限
     * @param more        更多权限
     * @return 合并后的权限
     */
    static AssetPermission[] merge(AssetPermission[] permissions, AssetPermission... more) {
        return Stream
            .concat(
                Stream.of(permissions),
                Stream.of(more)
            )
            .distinct()
            .toArray(AssetPermission[]::new);
    }

    String getValue();

//    /**
//     * 判断权限是否为查询权限
//     *
//     * @param permissions 权限列表
//     * @return 是否为查询权限
//     */
//    static boolean isForQuery(AssetPermission[] permissions) {
//        //为空或者只有一个查询权限
//        return permissions.length == 0 || (permissions.length == 1 && CrudAssetPermission.read.eq(permissions[0]));
//    }
}
