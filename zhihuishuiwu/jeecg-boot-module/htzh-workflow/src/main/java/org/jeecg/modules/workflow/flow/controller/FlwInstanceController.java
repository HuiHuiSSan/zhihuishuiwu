package org.jeecg.modules.workflow.flow.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;

import org.dromara.warm.flow.core.service.InsService;
import org.dromara.warm.flow.orm.entity.FlowDefinition;
import org.dromara.warm.flow.orm.entity.FlowInstance;
import org.jeecg.modules.workflow.flow.common.ConditionalOnEnable;
import org.jeecg.modules.workflow.flow.entity.bo.FlowCancelBo;
import org.jeecg.modules.workflow.flow.entity.bo.FlowInstanceBo;
import org.jeecg.modules.workflow.flow.entity.bo.FlowInvalidBo;
import org.jeecg.modules.workflow.flow.entity.vo.FlowInstanceVo;
import org.jeecg.modules.workflow.flow.service.IFlwDefinitionService;
import org.jeecg.modules.workflow.flow.service.IFlwInstanceService;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 流程实例管理 控制层
 *
 * @author may
 */
@ConditionalOnEnable
@RequiredArgsConstructor
@RestController
@RequestMapping("/workflow/instance")
public class FlwInstanceController   {

    private final InsService insService;
    private final IFlwInstanceService flwInstanceService;

    /**
     * 查询正在运行的流程实例列表
     *
     * @param flowInstanceBo 流程实例
     */
    @GetMapping("/pageByRunning")
    public Result<IPage<FlowInstanceVo>> selectRunningInstanceList(FlowInstanceBo flowInstanceBo,
                                                                   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                                                   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
                                                                   HttpServletRequest req) {
        return flwInstanceService.selectRunningInstanceList(flowInstanceBo, pageNo,pageSize,req);
    }

    /**
     * 查询已结束的流程实例列表
     *
     * @param flowInstanceBo 流程实例
     */
    @GetMapping("/pageByFinish")
    public Result<IPage<FlowInstanceVo>> selectFinishInstanceList(FlowInstanceBo flowInstanceBo,
                                                                  @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                                                  @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
                                                                  HttpServletRequest req) {
        return flwInstanceService.selectFinishInstanceList(flowInstanceBo, pageNo,pageSize,req);
    }

    /**
     * 根据业务id查询流程实例详细信息
     *
     * @param businessId 业务id
     */
    @GetMapping("/getInfo/{businessId}")
    public Result<FlowInstanceVo> getInfo(@PathVariable Long businessId) {
        return Result.ok(flwInstanceService.queryByBusinessId(businessId));
    }

    /**
     * 按照业务id删除流程实例
     *
     * @param businessIds 业务id
     */
    @DeleteMapping("/deleteByBusinessIds/{businessIds}")
    public Result<Void> deleteByBusinessIds(@PathVariable List<Long> businessIds) {
        return Result.ok(flwInstanceService.deleteByBusinessIds(businessIds)?"操作成功":"操作失败");
    }

    /**
     * 按照实例id删除流程实例
     *
     * @param instanceIds 实例id
     */
    @DeleteMapping("/deleteByInstanceIds/{instanceIds}")
    public Result<Void> deleteByInstanceIds(@PathVariable List<Long> instanceIds) {
        return Result.ok(flwInstanceService.deleteByInstanceIds(instanceIds)?"操作成功":"操作失败");
    }

    /**
     * 撤销流程
     *
     * @param bo 参数
     */
    @PutMapping("/cancelProcessApply")
    public Result<Void> cancelProcessApply(@RequestBody FlowCancelBo bo) {
        return Result.ok(flwInstanceService.cancelProcessApply(bo)?"操作成功":"操作失败");
    }

    /**
     * 激活/挂起流程实例
     *
     * @param id     流程实例id
     * @param active 激活/挂起
     */
    @PutMapping("/active/{id}")
    public Result<Boolean> active(@PathVariable Long id, @RequestParam boolean active) {
        return Result.ok(active ? insService.active(id) : insService.unActive(id));
    }

    /**
     * 获取当前登陆人发起的流程实例
     *
     * @param flowInstanceBo 参数
     */
    @GetMapping("/pageByCurrent")
    public Result<IPage<FlowInstanceVo>> selectCurrentInstanceList(FlowInstanceBo flowInstanceBo,
                                                                   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                                                   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
                                                                   HttpServletRequest req) {
        return flwInstanceService.selectCurrentInstanceList(flowInstanceBo,  pageNo,pageSize,req);
    }

    /**
     * 获取流程图，流程记录
     *
     * @param businessId 业务id
     */
    @GetMapping("/flowHisTaskList/{businessId}")
    public Result<Map<String, Object>> flowHisTaskList(@PathVariable String businessId) {
        return Result.ok(flwInstanceService.flowHisTaskList(businessId));
    }

    /**
     * 获取流程变量
     *
     * @param instanceId 流程实例id
     */
    @GetMapping("/instanceVariable/{instanceId}")
    public Result<Map<String, Object>> instanceVariable(@PathVariable Long instanceId) {
        return Result.ok(flwInstanceService.instanceVariable(instanceId));
    }

    /**
     * 作废流程
     *
     * @param bo 参数
     */
    @PostMapping("/invalid")
    public Result<Boolean> invalid(@Validated @RequestBody FlowInvalidBo bo) {
        return Result.ok(flwInstanceService.processInvalid(bo));
    }

}
