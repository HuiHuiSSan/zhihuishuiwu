package org.htzh.common.jetlinks.common.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author: chenqp
 * @Description
 * @Date: Created in 16:51 2024/10/12
 * @Modifeied By:
 */
@Data
@NoArgsConstructor // 添加无参构造
public class Sort {

    public Sort(String name, String order) {
        this.name = name;
        this.order = order;
    }

    private String name;
    private String order;
}
