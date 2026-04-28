package org.jeecg.modules.workflow.flow.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.workflow.flow.entity.bo.FlowTaskBo;
import org.jeecg.modules.workflow.flow.entity.vo.FlowHisTaskVo;
import org.jeecg.modules.workflow.flow.entity.vo.FlowTaskVo;

import java.util.List;


/**
 * 任务信息Mapper接口
 *
 * @author may
 * @date 2024-03-02
 */
@Mapper
public interface FlwTaskMapper {

    /**
     * 获取待办信息
     *
     * @param page         分页
     * @param queryWrapper 条件
     * @return 结果
     */
    Page<FlowTaskVo> getListRunTask(@Param("page") Page<FlowTaskVo> page, @Param(Constants.WRAPPER) Wrapper<FlowTaskBo> queryWrapper);

    /**
     * 获取待办信息
     *
     * @param queryWrapper 条件
     * @return 结果
     */
    List<FlowTaskVo> getListRunTask(@Param(Constants.WRAPPER) Wrapper<FlowTaskBo> queryWrapper);

    /**
     * 获取已办
     *
     * @param page         分页
     * @param queryWrapper 条件
     * @return 结果
     */
    Page<FlowHisTaskVo> getListFinishTask(@Param("page") Page<FlowTaskVo> page, @Param(Constants.WRAPPER) Wrapper<FlowTaskBo> queryWrapper);

    /**
     * 查询当前用户的抄送
     *
     * @param page         分页
     * @param queryWrapper 条件
     * @return 结果
     */
    Page<FlowTaskVo> getTaskCopyByPage(@Param("page") Page<FlowTaskVo> page, @Param(Constants.WRAPPER) QueryWrapper<FlowTaskBo> queryWrapper);

    void updateflowById(@Param("tableName") String tableName, @Param("businessId") String businessId, @Param("value") String value);

    String selectTableName(@Param("flowCode") String flowCode);

    void updateApplyflowById(String tableName, String businessId, String value);

    void updateApplyflowById3(String tableName, String businessId, String value);

    void updateApplyflowById4(String tableName, String businessId, String value);

    void updateYanShou(String tableName, String businessId, String message);

    void updateYanShou2(String tableName, String businessId, String message);

    String selectWorkOrderId(String businessId);
}
