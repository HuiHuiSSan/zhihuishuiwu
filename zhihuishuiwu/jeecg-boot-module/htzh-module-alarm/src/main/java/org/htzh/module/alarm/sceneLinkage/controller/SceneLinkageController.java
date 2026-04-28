package org.htzh.module.alarm.sceneLinkage.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.htzh.module.alarm.sceneLinkage.entity.SceneLinkage;
import org.htzh.module.alarm.sceneLinkage.entity.SceneRuleAlarm;
import org.htzh.module.alarm.sceneLinkage.service.ISceneLinkageService;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * @Description: 场景联动
 * @Author: jeecg-boot
 * @Date: 2025-07-28
 * @Version: V1.0
 */
@Tag(name = "场景联动")
@RestController
@RequestMapping("/alarm/sceneLinkage")
@Slf4j
public class SceneLinkageController {
    @Autowired
    private ISceneLinkageService sceneLinkageService;

    /**
     * 分页列表查询
     *
     * @param sceneLinkage
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    //@AutoLog(value = "场景联动-分页列表查询")
    @Operation(summary = "场景联动-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<SceneLinkage>> queryPageList(SceneLinkage sceneLinkage,
                                                     @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                     @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                     HttpServletRequest req) {
        Page<SceneLinkage> page = new Page<SceneLinkage>(pageNo, pageSize);
        IPage<SceneLinkage> pageList = sceneLinkageService.getSceneLinkagePage(sceneLinkage, page);
        return Result.OK(pageList);
    }

    /**
     *   添加
     *
     * @param sceneRuleAlarm
     * @return
     */
    @AutoLog(value = "场景联动-添加")
    @Operation(summary = "场景联动-添加")
    @RequiresPermissions("alarm:scene_linkage:add")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody SceneRuleAlarm sceneRuleAlarm) {
        sceneLinkageService.addScene(sceneRuleAlarm);
        return Result.OK("添加成功！");
    }

    /**
     *  编辑
     *
     * @param sceneRuleAlarm
     * @return
     */
    @AutoLog(value = "场景联动-编辑")
    @Operation(summary = "场景联动-编辑")
    @RequiresPermissions("alarm:scene_linkage:edit")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody  SceneRuleAlarm sceneRuleAlarm) {
		sceneLinkageService.editScene(sceneRuleAlarm);
        return Result.OK("编辑成功!");
    }

    /**
     *   启用某场景联动
     *
     * @param id
     * @return
     */
    @AutoLog(value = "场景联动-启用某场景联动")
    @Operation(summary = "场景联动-启用某场景联动")
//    @RequiresPermissions("alarm:scene_linkage:enable")
    @PutMapping(value = "/enable")
    public Result<JSONObject> enable(@RequestParam(name = "id", required = true) String id) {
        JSONObject jsonObject = sceneLinkageService.enableScene(id);
        if(jsonObject.getInteger("status") == 200){
            return Result.OK("启用成功!");
        }
        else{
            return Result.error(jsonObject.getString("message"));
        }
    }

    /**
     *   禁用某场景联动
     *
     * @param id
     * @return
     */
    @AutoLog(value = "场景联动-禁用某场景联动")
    @Operation(summary = "场景联动-禁用某场景联动")
//    @RequiresPermissions("alarm:scene_linkage:disable")
    @PutMapping(value = "/disable")
    public Result<String> disable(@RequestParam(name = "id", required = true) String id) {
        JSONObject jsonObject = sceneLinkageService.disableScene(id);
        if(jsonObject.getInteger("status") == 200){
            return Result.OK("禁用成功!");
        }
        else{
            return Result.error(jsonObject.getString("message"));
        }
    }

    /**
     *   通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "场景联动-通过id删除")
    @Operation(summary = "场景联动-通过id删除")
    @RequiresPermissions("alarm:scene_linkage:delete")
    @DeleteMapping(value = "/delete")
    public Result<JSONObject> delete(@RequestParam(name = "id", required = true) String id) {
        JSONObject jsonObject = sceneLinkageService.delScene(id);
        if(jsonObject.getInteger("status") == 200){
            return Result.OK("删除成功!");
        }
        else{
            return Result.error(jsonObject.getString("message"));
        }
    }

    /**
     *  批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "场景联动-批量删除")
    @Operation(summary = "场景联动-批量删除")
    @RequiresPermissions("alarm:scene_linkage:deleteBatch")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
//		this.sceneLinkageService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "场景联动-通过id查询")
    @Operation(summary = "场景联动-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<SceneLinkage> queryById(@RequestParam(name = "id", required = true) String id) {
        SceneLinkage sceneLinkage = sceneLinkageService.getSceneById(id);
		if(sceneLinkage==null) {
			return Result.error("未找到对应数据");
		}
        return Result.OK(sceneLinkage);
    }

//    /**
//    * 导出excel
//    *
//    * @param request
//    * @param sceneLinkage
//    */
//    @RequiresPermissions("alarm:scene_linkage:exportXls")
//    @RequestMapping(value = "/exportXls")
//    public ModelAndView exportXls(HttpServletRequest request, SceneLinkage sceneLinkage) {
//        return super.exportXls(request, sceneLinkage, SceneLinkage.class, "场景联动");
//    }


}
