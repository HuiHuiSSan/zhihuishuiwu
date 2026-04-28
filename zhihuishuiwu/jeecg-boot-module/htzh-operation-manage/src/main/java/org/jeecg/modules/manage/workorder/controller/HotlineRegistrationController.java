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
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.api.dto.message.MessageDTO;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.manage.workorder.entity.HotlineIssueTemplate;
import org.jeecg.modules.manage.workorder.entity.HotlineRegistration;
import org.jeecg.modules.manage.workorder.service.IHotlineIssueTemplateService;
import org.jeecg.config.JeecgBaseConfig;
import org.jeecg.modules.manage.workorder.service.IHotlineRegistrationService;
import org.jeecg.modules.manage.workorder.service.WorkOrderReceiverResolver;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.sql.DataSource;
import java.sql.Connection;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Description: 热线登记
 * @Author: jeecg-boot
 * @Date: 2025-11-07
 * @Version: V1.0
 */
@Slf4j
@RestController
@RequestMapping("/workorder/hotlineRegistration")
@RequiredArgsConstructor
public class HotlineRegistrationController extends JeecgController<HotlineRegistration, IHotlineRegistrationService> {

    private final IHotlineRegistrationService hotlineRegistrationService;
    private final IHotlineIssueTemplateService hotlineIssueTemplateService;
    private final DataSource dataSource;
    private final JeecgBaseConfig jeecgBaseConfig;
    private final WorkOrderReceiverResolver workOrderReceiverResolver;
    private final ISysBaseAPI sysBaseAPI;

    @AutoDict
    @GetMapping("/list")
    public Result<IPage<HotlineRegistration>> list(HotlineRegistration hotlineRegistration,
                                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                   HttpServletRequest req) {
        QueryWrapper<HotlineRegistration> queryWrapper = QueryGenerator.initQueryWrapper(hotlineRegistration, req.getParameterMap());
        applyReceiverFilter(queryWrapper);
        applyOverdueFilter(queryWrapper, req.getParameter("overdueStatus"));
        queryWrapper.orderByDesc("create_time");
        Page<HotlineRegistration> page = new Page<>(pageNo, pageSize);
        IPage<HotlineRegistration> pageList = hotlineRegistrationService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /** 仅查询当前用户创建或为工单接收人的记录（工单接收人可能多人，逗号分隔） */
    private void applyReceiverFilter(QueryWrapper<HotlineRegistration> queryWrapper) {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (loginUser != null && oConvertUtils.isNotEmpty(loginUser.getUsername())) {
            String username = loginUser.getUsername();
            queryWrapper.and(w -> w.eq("create_by", username)
                .or().eq("work_order_receiver", username)
                .or().apply("work_order_receiver LIKE (CAST({0} AS VARCHAR) || ',%')", username)
                .or().apply("work_order_receiver LIKE ('%,' || CAST({0} AS VARCHAR) || ',%')", username)
                .or().apply("work_order_receiver LIKE ('%,' || CAST({0} AS VARCHAR))", username));
        }
    }

    /**
     * 是否超期筛选：yes=已超期，no=未超期，空=不限制
     */
    private void applyOverdueFilter(QueryWrapper<HotlineRegistration> queryWrapper, String overdueStatus) {
        if (oConvertUtils.isEmpty(overdueStatus)) return;
        boolean pg = isPostgreSQL();
        String hoursExpr = pg
            ? "COALESCE((NULLIF(REGEXP_REPLACE(COALESCE(processing_limit,''), '[^0-9]', '', 'g'), ''))::integer, 0)"
            : "COALESCE(CAST(NULLIF(TRIM(processing_limit),'') AS UNSIGNED),0)";
        String deadlineExpr = pg
            ? "(create_time + (" + hoursExpr + " * interval '1 hour'))"
            : "DATE_ADD(create_time, INTERVAL " + hoursExpr + " HOUR)";
        if ("yes".equalsIgnoreCase(overdueStatus)) {
            queryWrapper.apply(deadlineExpr + " < NOW()");
        } else if ("no".equalsIgnoreCase(overdueStatus)) {
            queryWrapper.apply(deadlineExpr + " >= NOW()");
        }
    }

    private boolean isPostgreSQL() {
        try (Connection c = dataSource.getConnection()) {
            return c.getMetaData().getDatabaseProductName().toUpperCase().contains("POSTGRESQL");
        } catch (Exception e) {
            return false;
        }
    }

    /** 给片区负责人发送系统消息通知 */
    private void sendReceiverNotification(String receivers, String sourceType, String content, String fromUser) {
        if (oConvertUtils.isEmpty(receivers) || sysBaseAPI == null) return;
        try {
            MessageDTO msg = new MessageDTO(fromUser, receivers.trim(), "【" + sourceType + "】新工单通知", content);
            sysBaseAPI.sendSysAnnouncement(msg);
            log.info("已发送{}通知给片区负责人：{}", sourceType, receivers);
        } catch (Exception e) {
            log.warn("发送{}通知失败，接收人：{}，错误：{}", sourceType, receivers, e.getMessage());
        }
    }

    private static String truncateDesc(String desc, int maxLen) {
        if (desc == null) return "";
        return desc.length() <= maxLen ? desc : desc.substring(0, maxLen) + "…";
    }

    @PostMapping("/add")
    public Result<String> add(@RequestBody HotlineRegistration hotlineRegistration) {
        try {
            LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
            if (loginUser != null) {
                hotlineRegistration.setCreateBy(loginUser.getUsername());
                hotlineRegistration.setSysOrgCode(loginUser.getOrgCode());
            }
            String workOrderNo = hotlineRegistrationService.generateWorkOrderNo();
            hotlineRegistration.setWorkOrderNo(workOrderNo);
            String receiver = workOrderReceiverResolver.resolveReceiver(hotlineRegistration.getWorkOrderDesc());
            if (receiver != null) {
                hotlineRegistration.setWorkOrderReceiver(receiver);
            }
            hotlineRegistration.setCreateTime(new Date());
            hotlineRegistrationService.save(hotlineRegistration);
            sendReceiverNotification(hotlineRegistration.getWorkOrderReceiver(), "热线登记",
                "您有新的热线工单，请及时处理。工单描述：" + truncateDesc(hotlineRegistration.getWorkOrderDesc(), 80),
                loginUser != null ? loginUser.getUsername() : "system");
            return Result.OK("登记成功！");
        } catch (Exception e) {
            log.error("热线登记失败", e);
            return Result.error("登记失败: " + e.getMessage());
        }
    }

    @PutMapping("/edit")
    public Result<String> edit(@RequestBody HotlineRegistration hotlineRegistration) {
        HotlineRegistration dbEntity = hotlineRegistrationService.getById(hotlineRegistration.getId());
        if (dbEntity == null) {
            return Result.error("未找到对应的热线登记记录");
        }
        try {
            LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
            if (loginUser != null) {
                hotlineRegistration.setUpdateBy(loginUser.getUsername());
                hotlineRegistration.setSysOrgCode(dbEntity.getSysOrgCode());
            }
            hotlineRegistration.setCreateBy(dbEntity.getCreateBy());
            hotlineRegistration.setCreateTime(dbEntity.getCreateTime());
            hotlineRegistration.setWorkOrderNo(dbEntity.getWorkOrderNo());
            hotlineRegistration.setUpdateTime(new Date());
            String receiver = workOrderReceiverResolver.resolveReceiver(hotlineRegistration.getWorkOrderDesc());
            hotlineRegistration.setWorkOrderReceiver(receiver != null ? receiver : dbEntity.getWorkOrderReceiver());
            if (oConvertUtils.isNotEmpty(hotlineRegistration.getReplyPhoto()) || oConvertUtils.isNotEmpty(hotlineRegistration.getReplyRecording())) {
                hotlineRegistration.setIsReply("1");
                hotlineRegistration.setReplyTime(new Date());
            }
            hotlineRegistrationService.updateById(hotlineRegistration);
            return Result.OK("修改成功！");
        } catch (Exception e) {
            log.error("修改热线登记失败", e);
            return Result.error("修改失败: " + e.getMessage());
        }
    }

    @GetMapping("/queryById")
    public Result<HotlineRegistration> queryById(@RequestParam("id") String id) {
        HotlineRegistration hotlineRegistration = hotlineRegistrationService.getById(id);
        if (hotlineRegistration == null) {
            return Result.error("未找到对应的热线登记记录");
        }
        return Result.OK(hotlineRegistration);
    }

    @GetMapping("/issueTemplates")
    public Result<List<DictModel>> issueTemplates() {
        List<HotlineIssueTemplate> templateList = hotlineIssueTemplateService.lambdaQuery()
            .eq(HotlineIssueTemplate::getStatus, "1")
            .orderByAsc(HotlineIssueTemplate::getSortOrder)
            .orderByDesc(HotlineIssueTemplate::getCreateTime)
            .list();
        List<DictModel> data = templateList.stream()
            .map(item -> new DictModel(item.getId(), item.getTemplateText()))
            .collect(Collectors.toList());
        return Result.OK(data);
    }

    /** 热线登记导出（与列表相同筛选条件，含是否超期） */
    @GetMapping("/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, HotlineRegistration hotlineRegistration) {
        QueryWrapper<HotlineRegistration> queryWrapper = QueryGenerator.initQueryWrapper(hotlineRegistration, request.getParameterMap());
        applyReceiverFilter(queryWrapper);
        applyOverdueFilter(queryWrapper, request.getParameter("overdueStatus"));
        String selections = request.getParameter("selections");
        if (oConvertUtils.isNotEmpty(selections)) {
            queryWrapper.in("id", Arrays.asList(selections.split(",")));
        }
        queryWrapper.orderByDesc("create_time");
        List<HotlineRegistration> exportList = hotlineRegistrationService.list(queryWrapper);
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "热线登记");
        mv.addObject(NormalExcelConstants.CLASS, HotlineRegistration.class);
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        ExportParams exportParams = new ExportParams("热线登记报表", "导出人:" + (sysUser != null ? sysUser.getRealname() : ""), "热线登记");
        if (jeecgBaseConfig != null && jeecgBaseConfig.getPath() != null) {
            exportParams.setImageBasePath(jeecgBaseConfig.getPath().getUpload());
        }
        mv.addObject(NormalExcelConstants.PARAMS, exportParams);
        mv.addObject(NormalExcelConstants.DATA_LIST, exportList);
        return mv;
    }
}

