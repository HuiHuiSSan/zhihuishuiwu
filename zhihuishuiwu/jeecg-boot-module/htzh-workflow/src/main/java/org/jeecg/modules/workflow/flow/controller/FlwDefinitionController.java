package org.jeecg.modules.workflow.flow.controller;

import cn.hutool.core.convert.Convert;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.warm.flow.core.entity.Definition;
import org.dromara.warm.flow.core.enums.PublishStatus;
import org.dromara.warm.flow.core.service.DefService;
import org.dromara.warm.flow.orm.entity.FlowDefinition;
import org.jeecg.modules.workflow.flow.common.ConditionalOnEnable;
import org.jeecg.modules.workflow.flow.entity.vo.FlowDefinitionVo;
import org.jeecg.modules.workflow.flow.mapper.FlwCategoryMapper;
import org.jeecg.modules.workflow.flow.service.IFlwDefinitionService;
import org.jeecg.modules.workflow.flow.utils.StreamUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.List;

/**
 * 流程定义管理 控制层
 *
 * @author may
 */
@ConditionalOnEnable
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/workflow/definition")
public class FlwDefinitionController {

    private final DefService defService;
    private final IFlwDefinitionService flwDefinitionService;

    private final FlwCategoryMapper flwCategoryMapper;
    /**
     * 查询流程定义列表
     *
     */
    @GetMapping("/list")
    public Result<IPage<FlowDefinitionVo>> list(FlowDefinition flowDefinition,
                                                @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                                @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
                                                HttpServletRequest req) {


        return Result.OK(flwDefinitionService.queryList(flowDefinition, pageNo,pageSize,req));

    }

    /**
     * 查询未发布的流程定义列表
     *
     * @param flowDefinition 参数
     */
    @GetMapping("/unPublishList")
    public Result<IPage<FlowDefinitionVo>> unPublishList(FlowDefinition flowDefinition,
                                                         @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                                         @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
                                                         HttpServletRequest req) {
        return flwDefinitionService.unPublishList(flowDefinition, pageNo,pageSize,req);
    }

    /**
     * 获取流程定义详细信息
     *
     * @param id 流程定义id
     */
    @GetMapping(value = "/{id}")
    public Result<Definition> getInfo(@PathVariable Long id) {
        return Result.ok(defService.getById(id));
    }

    /**
     * 新增流程定义
     *
     * @param flowDefinition 参数
     */
    @PostMapping
    @Transactional(rollbackFor = Exception.class)
    public Result<Boolean> add(@RequestBody FlowDefinition flowDefinition) {
        return Result.ok(defService.checkAndSave(flowDefinition));
    }

    /**
     * 修改流程定义
     *
     * @param flowDefinition 参数
     */
    @PutMapping
    @Transactional(rollbackFor = Exception.class)
    public Result<Boolean> edit(@RequestBody FlowDefinition flowDefinition) {
        return Result.ok(defService.updateById(flowDefinition));
    }

    /**
     * 发布流程定义
     *
     * @param id 流程定义id
     */
    @PutMapping("/publish/{id}")
    public Result<Boolean> publish(@PathVariable Long id) {
        return Result.ok(flwDefinitionService.publish(id));
    }

    /**
     * 取消发布流程定义
     *
     * @param id 流程定义id
     */
    @PutMapping("/unPublish/{id}")
    @Transactional(rollbackFor = Exception.class)
    public Result<Boolean> unPublish(@PathVariable Long id) {
        return Result.ok(defService.unPublish(id));
    }

    /**
     * 删除流程定义
     */
    @DeleteMapping("/{ids}")
    public Result<Void> remove(@PathVariable List<Long> ids) {
        return Result.ok(flwDefinitionService.removeDef(ids)?"操作成功":"操作失败");
    }

    /**
     * 复制流程定义
     *
     * @param id 流程定义id
     */
    @PostMapping("/copy/{id}")
    @Transactional(rollbackFor = Exception.class)
    public Result<Boolean> copy(@PathVariable Long id) {
        return Result.ok(defService.copyDef(id));
    }


    /**
     * 获取流程定义JSON字符串
     *
     * @param id 流程定义id
     */
    @GetMapping("/xmlString/{id}")
    public Result<String> xmlString(@PathVariable Long id) {
        return Result.ok(defService.exportJson(id));
    }

    /**
     * 激活/挂起流程定义
     *
     * @param id     流程定义id
     * @param active 激活/挂起
     */
    @PutMapping("/active/{id}")
    @Transactional(rollbackFor = Exception.class)
    public Result<Boolean> active(@PathVariable Long id, @RequestParam boolean active) {
        return Result.ok(active ? defService.active(id) : defService.unActive(id));
    }


    private LambdaQueryWrapper<FlowDefinition> buildQueryWrapper(FlowDefinition flowDefinition) {
        LambdaQueryWrapper<FlowDefinition> wrapper = Wrappers.lambdaQuery();
        wrapper.like(StringUtils.isNotBlank(flowDefinition.getFlowCode()), FlowDefinition::getFlowCode, flowDefinition.getFlowCode());
        wrapper.like(StringUtils.isNotBlank(flowDefinition.getFlowName()), FlowDefinition::getFlowName, flowDefinition.getFlowName());
        if (StringUtils.isNotBlank(flowDefinition.getCategory())) {
            List<Long> categoryIds = flwCategoryMapper.selectCategoryIdsByParentId(Convert.toLong(flowDefinition.getCategory()));
            wrapper.in(FlowDefinition::getCategory, StreamUtils.toList(categoryIds, Convert::toStr));
        }
        wrapper.orderByDesc(FlowDefinition::getCreateTime);
        return wrapper;
    }

}
