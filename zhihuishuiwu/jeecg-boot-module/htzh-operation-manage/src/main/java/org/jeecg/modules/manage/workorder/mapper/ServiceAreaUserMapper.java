package org.jeecg.modules.manage.workorder.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.manage.workorder.entity.ServiceAreaUser;
import org.jeecg.modules.manage.workorder.entity.ServiceAreaUserVo;

import java.util.List;

/**
 * @Description: 片区负责人 Mapper
 * @Author: jeecg-boot
 * @Date: 2025-02
 * @Version: V1.0
 */
public interface ServiceAreaUserMapper extends BaseMapper<ServiceAreaUser> {

    /**
     * 根据片区ID查询负责人列表（含用户姓名）
     */
    List<ServiceAreaUserVo> listUserByAreaId(@Param("areaId") String areaId);
}
