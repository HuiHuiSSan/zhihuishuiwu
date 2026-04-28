package org.jeecg.modules.workflow.flow.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;

import org.dromara.warm.flow.core.entity.Node;
import org.dromara.warm.flow.orm.entity.FlowNode;
import org.jeecg.common.api.dto.UserDTO;
import org.jeecg.modules.workflow.flow.common.ConditionalOnEnable;
import org.jeecg.modules.workflow.flow.entity.StartProcessReturnDTO;
import org.jeecg.modules.workflow.flow.entity.bo.*;
import org.jeecg.modules.workflow.flow.entity.vo.*;
import org.jeecg.modules.workflow.flow.service.IFlwTaskService;
import org.jeecg.common.api.vo.Result;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 任务管理 控制层
 *
 * @author may
 */
@ConditionalOnEnable
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/workflow/task")
public class FlwTaskController   {

    private final IFlwTaskService flwTaskService;

    /**
     * 启动任务
     *
     * @param startProcessBo 启动流程参数
     */
    @PostMapping("/startWorkFlow")
    public Result<StartProcessReturnDTO> startWorkFlow(@RequestBody StartProcessBo startProcessBo) {
        StartProcessReturnDTO startProcessReturn = flwTaskService.startWorkFlow(startProcessBo);
        return Result.ok(startProcessReturn);
    }

    /**
     * 办理任务
     *
     * @param completeTaskBo 办理任务参数
     */
    @PostMapping("/completeTask")
    public Result<Void> completeTask(@RequestBody CompleteTaskBo completeTaskBo) {
        flwTaskService.completeTask(completeTaskBo);
        return Result.ok();
    }

    /**
     * 查询当前用户的待办任务
     *
     * @param flowTaskBo 参数
     */
    @GetMapping("/pageByTaskWait")
    public Result<IPage<FlowTaskVo>>pageByTaskWait(FlowTaskBo flowTaskBo,
                                                   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                                   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
                                                   HttpServletRequest req) {
        return flwTaskService.pageByTaskWait(flowTaskBo,  pageNo,pageSize,req);
    }

    /**
     * 查询当前用户的已办任务
     *
     * @param flowTaskBo 参数
     */

    @GetMapping("/pageByTaskFinish")
    public Result<IPage<FlowHisTaskVo>> pageByTaskFinish(FlowTaskBo flowTaskBo,
                                                         @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                                         @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
                                                         HttpServletRequest req) {
        return flwTaskService.pageByTaskFinish(flowTaskBo,  pageNo,pageSize,req);
    }

    /**
     * 查询待办任务
     *
     * @param flowTaskBo 参数
     */
    @GetMapping("/pageByAllTaskWait")
    public Result<IPage<FlowTaskVo>> pageByAllTaskWait(FlowTaskBo flowTaskBo,
                                                       @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                                       @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
                                                       HttpServletRequest req) {
        return flwTaskService.pageByAllTaskWait(flowTaskBo,  pageNo,pageSize,req);
    }

    /**
     * 查询已办任务
     *
     * @param flowTaskBo 参数
     */
    @GetMapping("/pageByAllTaskFinish")
    public Result<IPage<FlowHisTaskVo>> pageByAllTaskFinish(FlowTaskBo flowTaskBo,
                                                            @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                                            @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
                                                            HttpServletRequest req) {
        return flwTaskService.pageByAllTaskFinish(flowTaskBo,  pageNo,pageSize,req);
    }

    /**
     * 查询当前用户的抄送
     *
     * @param flowTaskBo 参数
     */
    @GetMapping("/pageByTaskCopy")
    public Result<IPage<FlowTaskVo>> pageByTaskCopy(FlowTaskBo flowTaskBo,
                                                    @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                                    @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
                                                    HttpServletRequest req) {
        return flwTaskService.pageByTaskCopy(flowTaskBo,  pageNo,pageSize,req);
    }

    /**
     * 根据taskId查询代表任务
     *
     * @param taskId 任务id
     */
    @GetMapping("/getTask/{taskId}")
    public Result<FlowTaskVo> getTask(@PathVariable Long taskId) {
        return Result.ok(flwTaskService.selectById(taskId));
    }

    /**
     * 获取下一节点信息
     *
     * @param bo 参数
     */
    @PostMapping("/getNextNodeList")
    public Result<List<FlowNode>> getNextNodeList(@RequestBody FlowNextNodeBo bo) {
        return Result.ok(flwTaskService.getNextNodeList(bo));
    }

    /**
     * 终止任务
     *
     * @param bo 参数
     */
    @PostMapping("/terminationTask")
    public Result<Boolean> terminationTask(@RequestBody FlowTerminationBo bo) {
        return Result.ok(flwTaskService.terminationTask(bo));
    }

    /**
     * 任务操作
     *
     * @param bo            参数
     * @param taskOperation 操作类型，委派 delegateTask、转办 transferTask、加签 addSignature、减签 reductionSignature
     */
    @PostMapping("/taskOperation/{taskOperation}")
    public Result<Void> taskOperation(@Validated @RequestBody TaskOperationBo bo, @PathVariable String taskOperation) {
        flwTaskService.taskOperation(bo, taskOperation);
        return Result.ok();
    }

    /**
     * 修改任务办理人
     *
     * @param taskIdList 任务id
     * @param userId     办理人id
     */
    @PutMapping("/updateAssignee/{userId}")
    public Result<Void> updateAssignee(@RequestBody List<Long> taskIdList, @PathVariable String userId) {
        flwTaskService.updateAssignee(taskIdList, userId);
        return Result.ok();
    }

    /**
     * 驳回审批
     *
     * @param bo 参数
     */
    @PostMapping("/backProcess")
    public Result<Void> backProcess( @RequestBody BackProcessBo bo) {
        flwTaskService.backProcess(bo);
        return Result.ok();
    }

    /**
     * 获取可驳回的前置节点
     *
     * @param definitionId 流程定义id
     * @param nowNodeCode  当前节点
     */
    @GetMapping("/getBackTaskNode/{definitionId}/{nowNodeCode}")
    public Result<List<Node>> getBackTaskNode(@PathVariable Long definitionId, @PathVariable String nowNodeCode) {
        return Result.ok(flwTaskService.getBackTaskNode(definitionId, nowNodeCode));
    }

    /**
     * 获取当前任务的所有办理人
     *
     * @param taskId 任务id
     */
    @GetMapping("/currentTaskAllUser/{taskId}")
    public Result<List<UserDTO>> currentTaskAllUser(@PathVariable Long taskId) {
        return Result.ok(flwTaskService.currentTaskAllUser(taskId));
    }

}
