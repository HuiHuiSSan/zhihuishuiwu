package org.htzh.common.jetlinks.common.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

/**
 * @Author: zy.wang
 * @Description 搜索条件类
 * @Date: Created in 2025/07/02
 * @Modifeied By:
 */

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CommonRequestParam {

    private Integer pageIndex;
    private Integer pageSize;

    private Boolean paging;

    private List<Sort> sorts;

    private List<Term> terms;


}
