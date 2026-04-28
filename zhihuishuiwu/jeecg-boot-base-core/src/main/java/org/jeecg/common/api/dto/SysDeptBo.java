package org.jeecg.common.api.dto;


import lombok.Data;

import java.util.HashMap;
import java.util.Map;


/**
 * 部门业务对象 sys_dept
 *
 * @author Michelle.Chung
 */

@Data
public class SysDeptBo   {

    /**
     * 部门id
     */
    private Long deptId;

    /**
     * 父部门ID
     */
    private Long parentId;

    /**
     * 部门名称
     */
    private String deptName;

    /**
     * 部门类别编码
     */
    private String deptCategory;

    /**
     * 显示顺序
     */
    private Integer orderNum;

    /**
     * 负责人
     */
    private Long leader;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 部门状态（0正常 1停用）
     */
    private String status;

    /**
     * 归属部门id（部门树）
     */
    private Long belongDeptId;


    private Map<String, Object> params = new HashMap<>();

}
