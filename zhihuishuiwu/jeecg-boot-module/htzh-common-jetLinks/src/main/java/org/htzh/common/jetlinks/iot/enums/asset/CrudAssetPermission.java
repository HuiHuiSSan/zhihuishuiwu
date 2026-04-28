package org.htzh.common.jetlinks.iot.enums.asset;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.htzh.common.jetlinks.iot.constants.asset.AssetPermission;

/**
 * 增删改查权限,请勿修改枚举顺序
 *
 * @author zhouhao
 * @since 1.2
 */
@Getter
@AllArgsConstructor
public enum CrudAssetPermission implements AssetPermission {

    read("查看"),
    save("编辑"),
    delete("删除"),
    share("共享");

    public static  final String permission_read = "read";
    public static  final String permission_save = "save";
    public static  final String permission_delete = "delete";


    private final String text;

    public String getValue() {
        return name();
    }


}
