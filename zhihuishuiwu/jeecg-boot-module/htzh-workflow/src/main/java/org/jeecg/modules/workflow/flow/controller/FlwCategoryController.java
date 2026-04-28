package org.jeecg.modules.workflow.flow.controller;

import cn.hutool.core.lang.tree.Tree;
import lombok.RequiredArgsConstructor;
import org.jeecg.modules.workflow.flow.common.ConditionalOnEnable;
import org.jeecg.modules.workflow.flow.common.constant.FlowConstant;
import org.jeecg.modules.workflow.flow.entity.bo.FlowCategoryBo;
import org.jeecg.modules.workflow.flow.entity.vo.FlowCategoryVo;
import org.jeecg.modules.workflow.flow.service.IFlwCategoryService;
import org.jeecg.common.api.vo.Result;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 流程分类
 *
 * @author may
 */
@ConditionalOnEnable
@RequiredArgsConstructor
@RestController
@RequestMapping("/workflow/category")
public class FlwCategoryController  {

    private final IFlwCategoryService flwCategoryService;

    /**
     * 查询流程分类列表
     */
    @GetMapping("/list")
    public Result<List<FlowCategoryVo>> list(FlowCategoryBo bo) {
        List<FlowCategoryVo> list = flwCategoryService.queryList(bo);
        return Result.ok(list);
    }

    /**
     * 获取流程分类详细信息
     *
     * @param categoryId 主键
     */
    @GetMapping("/{categoryId}")
    public Result<FlowCategoryVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long categoryId) {
        flwCategoryService.checkCategoryDataScope(categoryId);
        return Result.ok(flwCategoryService.queryById(categoryId));
    }

    /**
     * 新增流程分类
     */

    @PostMapping()
    public Result<Void> add( @RequestBody FlowCategoryBo category) {
        if (!flwCategoryService.checkCategoryNameUnique(category)) {
            return Result.error("新增流程分类'" + category.getCategoryName() + "'失败，流程分类名称已存在");
        }
        return Result.OK(flwCategoryService.insertByBo(category)>0?"操作成功":"操作失败");
    }

    /**
     * 修改流程分类
     */

    @PutMapping()
    public Result<Void> edit( @RequestBody FlowCategoryBo category) {
        Long categoryId = category.getCategoryId();
        flwCategoryService.checkCategoryDataScope(categoryId);
        if (!flwCategoryService.checkCategoryNameUnique(category)) {
            return Result.error("修改流程分类'" + category.getCategoryName() + "'失败，流程分类名称已存在");
        } else if (category.getParentId().equals(categoryId)) {
            return Result.error("修改流程分类'" + category.getCategoryName() + "'失败，上级流程分类不能是自己");
        }
        return Result.OK(flwCategoryService.updateByBo(category)>0?"操作成功":"操作失败");
    }

    /**
     * 删除流程分类
     *
     * @param categoryId 主键
     */
    @DeleteMapping("/{categoryId}")
    public Result<Void> remove(@PathVariable Long categoryId) {
        if (FlowConstant.FLOW_CATEGORY_ID.equals(categoryId)) {
            return Result.error("默认流程分类,不允许删除");
        }
        if (flwCategoryService.hasChildByCategoryId(categoryId)) {
            return Result.error("存在下级流程分类,不允许删除");
        }
        if (flwCategoryService.checkCategoryExistDefinition(categoryId)) {
            return Result.error("流程分类存在流程定义,不允许删除");
        }
        return Result.ok(flwCategoryService.deleteWithValidById(categoryId)>0?"操作成功":"操作失败");
    }

    /**
     * 获取流程分类树列表
     *
     * @param categoryBo 流程分类
     */
    @GetMapping("/categoryTree")
    public Result<List<Tree<String>>> categoryTree(FlowCategoryBo categoryBo) {
        return Result.ok(flwCategoryService.selectCategoryTreeList(categoryBo));
    }

}
