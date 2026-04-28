package org.jeecg.modules.manage.workorder.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoDict;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.manage.workorder.entity.HotlineIssueTemplate;
import org.jeecg.modules.manage.workorder.service.IHotlineIssueTemplateService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Date;

/**
 * @Description: 热线常用故障描述模板
 * @Author: jeecg-boot
 * @Date: 2025-11-10
 * @Version: V1.0
 */
@Slf4j
@RestController
@RequestMapping("/workorder/hotlineIssueTemplate")
@RequiredArgsConstructor
public class HotlineIssueTemplateController extends JeecgController<HotlineIssueTemplate, IHotlineIssueTemplateService> {

    private final IHotlineIssueTemplateService hotlineIssueTemplateService;

    @AutoDict
    @GetMapping("/list")
    public Result<IPage<HotlineIssueTemplate>> list(HotlineIssueTemplate template,
                                                    @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                    @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                    HttpServletRequest req) {

        QueryWrapper<HotlineIssueTemplate> queryWrapper = QueryGenerator.initQueryWrapper(template, req.getParameterMap());
        queryWrapper.orderByAsc("sort_order").orderByDesc("create_time");
        Page<HotlineIssueTemplate> page = new Page<>(pageNo, pageSize);
        return Result.OK(hotlineIssueTemplateService.page(page, queryWrapper));
    }

    @PostMapping("/add")
    public Result<String> add(@RequestBody HotlineIssueTemplate template) {
        try {
            LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
            if (loginUser != null) {
                template.setCreateBy(loginUser.getUsername());
                template.setSysOrgCode(loginUser.getOrgCode());
            }
            template.setCreateTime(new Date());
            hotlineIssueTemplateService.save(template);
            return Result.OK("新增成功！");
        } catch (Exception e) {
            log.error("新增常用故障描述失败", e);
            return Result.error("新增失败: " + e.getMessage());
        }
    }

    @PutMapping("/edit")
    public Result<String> edit(@RequestBody HotlineIssueTemplate template) {
        HotlineIssueTemplate dbEntity = hotlineIssueTemplateService.getById(template.getId());
        if (dbEntity == null) {
            return Result.error("未找到对应的模板信息");
        }
        try {
            LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
            if (loginUser != null) {
                template.setUpdateBy(loginUser.getUsername());
            }
            template.setCreateBy(dbEntity.getCreateBy());
            template.setCreateTime(dbEntity.getCreateTime());
            template.setSysOrgCode(dbEntity.getSysOrgCode());
            template.setUpdateTime(new Date());
            hotlineIssueTemplateService.updateById(template);
            return Result.OK("编辑成功！");
        } catch (Exception e) {
            log.error("编辑常用故障描述失败", e);
            return Result.error("编辑失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/delete")
    public Result<String> delete(@RequestParam("id") String id) {
        HotlineIssueTemplate dbEntity = hotlineIssueTemplateService.getById(id);
        if (dbEntity == null) {
            return Result.error("未找到对应的模板信息");
        }
        hotlineIssueTemplateService.removeById(id);
        return Result.OK("删除成功！");
    }

    @DeleteMapping("/deleteBatch")
    public Result<String> deleteBatch(@RequestParam("ids") String ids) {
        hotlineIssueTemplateService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功！");
    }

    @GetMapping("/queryById")
    public Result<HotlineIssueTemplate> queryById(@RequestParam("id") String id) {
        HotlineIssueTemplate template = hotlineIssueTemplateService.getById(id);
        if (template == null) {
            return Result.error("未找到对应的模板信息");
        }
        return Result.OK(template);
    }
}


