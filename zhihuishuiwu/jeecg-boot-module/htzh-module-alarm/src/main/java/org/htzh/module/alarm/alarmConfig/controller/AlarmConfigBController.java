package org.htzh.module.alarm.alarmConfig.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.htzh.common.jetlinks.iot.entity.rule.AlarmRuleBindEntity;
import org.htzh.module.alarm.alarmConfig.entity.AlarmConfig;
import org.htzh.module.alarm.alarmConfig.service.IAlarmConfigService;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * @Description: 报警配置
 * @Author: jeecg-boot
 * @Date: 2025-07-23
 * @Version: V1.0
 */
@Tag(name = "报警配置")
@RestController
@RequestMapping("/alarmConfig/alarmConfig")
@Slf4j
public class AlarmConfigBController {
    @Autowired
    private IAlarmConfigService alarmConfigService;


    /**
     * 分页列表查询
     *
     * @return
     */
    @Operation(summary = "报警配置-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<AlarmConfig>> queryPageList(AlarmConfig alarmConfig,
                                                    @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                    @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                    HttpServletRequest req
    ) {
        Page<AlarmConfig> page = new Page<>(pageNo, pageSize);

        IPage<AlarmConfig> pageList = alarmConfigService.getAlarmConfigPage(alarmConfig, page);
        return Result.OK(pageList);
    }

    /**
     * 未关联场景联动分页列表查询
     *
     * @return
     */
    @Operation(summary = "报警配置-未关联场景联动分页列表查询")
    @GetMapping(value = "/unSceneList")
    public Result<IPage<AlarmConfig>> queryPageUnSceneList(AlarmRuleBindEntity alarmRuleBind,
                                                           @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                           @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                           HttpServletRequest req
    ) {
        Page<AlarmConfig> page = new Page<>(pageNo, pageSize);

        IPage<AlarmConfig> pageList = alarmConfigService.getAlarmConfigUnScenePage(alarmRuleBind, page);
        return Result.OK(pageList);
    }

    /**
     *   添加
     *
     * @param alarmConfig
     * @return
     */
    @AutoLog(value = "报警配置-添加")
    @Operation(summary = "报警配置-添加")
    @RequiresPermissions("alarmConfig:alarm_config:add")
    @PostMapping(value = "/add")
    public Result<JSONObject> add(@RequestBody AlarmConfig alarmConfig) {
        JSONObject jsonObject = alarmConfigService.addAlarmConfig(alarmConfig);
        return Result.OK(jsonObject);
    }

    /**
     *  编辑
     *
     * @param alarmConfig
     * @return
     */
    @AutoLog(value = "报警配置-编辑")
    @Operation(summary = "报警配置-编辑")
    @RequiresPermissions("alarmConfig:alarm_config:edit")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<JSONObject> edit(@RequestBody AlarmConfig alarmConfig) {
        JSONObject jsonObject = alarmConfigService.editAlarmConfig(alarmConfig);

        return Result.OK(jsonObject);
    }

    /**
     *   通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "报警配置-通过id删除")
    @Operation(summary = "报警配置-通过id删除")
    @RequiresPermissions("alarmConfig:alarm_config:delete")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        JSONObject jsonObject = alarmConfigService.delAlarmConfig(id);
        return Result.OK("删除成功!");
    }

    /**
     *  批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "报警配置-批量删除")
    @Operation(summary = "报警配置-批量删除")
    @RequiresPermissions("alarmConfig:alarm_config:deleteBatch")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        return Result.OK(alarmConfigService.delBatchAlarmConfig(ids));
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "报警配置-通过id查询")
    @Operation(summary = "报警配置-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<AlarmConfig> queryById(@RequestParam(name = "id", required = true) String id) {
        AlarmConfig alarmConfig = alarmConfigService.getAlarmConfigById(id);
        if (alarmConfig == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(alarmConfig);
    }

//    /**
//     * 导出excel
//     *
//     * @param request
//     * @param alarmConfig
//     */
//    @RequiresPermissions("alarmConfig:alarm_config:exportXls")
//    @RequestMapping(value = "/exportXls")
//    public ModelAndView exportXls(HttpServletRequest request, AlarmConfig alarmConfig) {
//        return super.exportXls(request, alarmConfig, AlarmConfig.class, "报警配置");
//    }


}
