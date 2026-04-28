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
import org.jeecg.common.api.dto.message.MessageDTO;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.config.JeecgBaseConfig;
import org.jeecg.modules.manage.workorder.entity.Registration12345;
import org.jeecg.modules.manage.workorder.service.BaiduOcrService;
import org.jeecg.modules.manage.workorder.service.IRegistration12345Service;
import org.jeecg.modules.manage.workorder.service.WorkOrderReceiverResolver;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.sql.DataSource;
import java.sql.Connection;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 12345 工单登记（独立接口、独立表）
 */
@Slf4j
@RestController
@RequestMapping("/workorder/registration12345")
@RequiredArgsConstructor
public class Registration12345Controller extends JeecgController<Registration12345, IRegistration12345Service> {

    private final IRegistration12345Service registration12345Service;
    private final JeecgBaseConfig jeecgBaseConfig;
    private final WorkOrderReceiverResolver workOrderReceiverResolver;
    private final DataSource dataSource;
    private final ISysBaseAPI sysBaseAPI;
    private final BaiduOcrService baiduOcrService;

    @AutoDict
    @GetMapping("/list")
    public Result<IPage<Registration12345>> list(Registration12345 query,
                                                  @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                  @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                  HttpServletRequest req) {

        QueryWrapper<Registration12345> queryWrapper = QueryGenerator.initQueryWrapper(query, req.getParameterMap());
        applyReceiverFilter(queryWrapper);
        applyOverdueFilter(queryWrapper, req.getParameter("overdueStatus"));
        queryWrapper.orderByDesc("create_time");
        Page<Registration12345> page = new Page<>(pageNo, pageSize);
        IPage<Registration12345> pageList = registration12345Service.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /** 仅查询当前用户创建或为工单接收人的记录（工单接收人可能多人，逗号分隔） */
    private void applyReceiverFilter(QueryWrapper<Registration12345> queryWrapper) {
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

    /** 是否超期筛选：yes=已超期，no=未超期，空=不限制 */
    private void applyOverdueFilter(QueryWrapper<Registration12345> queryWrapper, String overdueStatus) {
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
    public Result<String> add(@RequestBody Registration12345 entity) {
        try {
            LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
            if (loginUser != null) {
                entity.setCreateBy(loginUser.getUsername());
                entity.setSysOrgCode(loginUser.getOrgCode());
            }
            String receiver = workOrderReceiverResolver.resolveReceiver(entity.getWorkOrderDesc());
            if (receiver != null) {
                entity.setWorkOrderReceiver(receiver);
            }
            entity.setCreateTime(new Date());
            registration12345Service.save(entity);
            sendReceiverNotification(entity.getWorkOrderReceiver(), "12345登记",
                "您有新的12345工单，请及时处理。工单描述：" + truncateDesc(entity.getWorkOrderDesc(), 80),
                loginUser != null ? loginUser.getUsername() : "system");
            return Result.OK("登记成功！");
        } catch (Exception e) {
            log.error("12345登记失败", e);
            return Result.error("登记失败: " + e.getMessage());
        }
    }

    @PutMapping("/edit")
    public Result<String> edit(@RequestBody Registration12345 entity) {
        Registration12345 db = registration12345Service.getById(entity.getId());
        if (db == null) {
            return Result.error("未找到对应记录");
        }
        try {
            LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
            if (loginUser != null) {
                entity.setUpdateBy(loginUser.getUsername());
                entity.setSysOrgCode(db.getSysOrgCode());
            }
            entity.setCreateBy(db.getCreateBy());
            entity.setCreateTime(db.getCreateTime());
            entity.setUpdateTime(new Date());
            String receiver = workOrderReceiverResolver.resolveReceiver(entity.getWorkOrderDesc());
            entity.setWorkOrderReceiver(receiver != null ? receiver : db.getWorkOrderReceiver());
            if (oConvertUtils.isNotEmpty(entity.getReplyPhoto()) || oConvertUtils.isNotEmpty(entity.getReplyRecording())) {
                entity.setIsReply("1");
                entity.setReplyTime(new Date());
            }
            registration12345Service.updateById(entity);
            return Result.OK("修改成功！");
        } catch (Exception e) {
            log.error("12345修改失败", e);
            return Result.error("修改失败: " + e.getMessage());
        }
    }

    /** 百度 OCR 识别工单截图，每月限制 500 次。接收 base64 图片（避免 multipart 与前端 defHttp 冲突） */
    @PostMapping("/ocr")
    public Result<String> ocr(@RequestBody java.util.Map<String, String> body) {
        String base64 = body != null ? body.get("image") : null;
        if (oConvertUtils.isEmpty(base64)) {
            return Result.error("请上传图片");
        }
        if (base64.length() > 6 * 1024 * 1024) {
            return Result.error("图片大小不能超过 4MB");
        }
        try {
            String data = base64;
            if (data.contains(",")) {
                data = data.substring(data.indexOf(',') + 1);
            }
            byte[] bytes = java.util.Base64.getDecoder().decode(data);
            if (bytes == null || bytes.length == 0) {
                return Result.error("图片格式无效");
            }
            String text = baiduOcrService.recognize(bytes);
            return Result.OK(text);
        } catch (IllegalArgumentException e) {
            return Result.error("图片 base64 格式无效");
        } catch (IllegalStateException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("OCR 识别失败", e);
            return Result.error("识别失败: " + e.getMessage());
        }
    }

    /** 查询本月 OCR 剩余可用次数 */
    @GetMapping("/ocr/usage")
    public Result<java.util.Map<String, Object>> ocrUsage() {
        return Result.OK(baiduOcrService.getUsageInfo());
    }

    @GetMapping("/queryById")
    public Result<Registration12345> queryById(@RequestParam("id") String id) {
        Registration12345 entity = registration12345Service.getById(id);
        if (entity == null) {
            return Result.error("未找到对应记录");
        }
        return Result.OK(entity);
    }

    @GetMapping("/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, Registration12345 query) {
        QueryWrapper<Registration12345> queryWrapper = QueryGenerator.initQueryWrapper(query, request.getParameterMap());
        applyReceiverFilter(queryWrapper);
        applyOverdueFilter(queryWrapper, request.getParameter("overdueStatus"));
        String selections = request.getParameter("selections");
        if (oConvertUtils.isNotEmpty(selections)) {
            queryWrapper.in("id", Arrays.asList(selections.split(",")));
        }
        queryWrapper.orderByDesc("create_time");
        List<Registration12345> exportList = registration12345Service.list(queryWrapper);
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "12345工单");
        mv.addObject(NormalExcelConstants.CLASS, Registration12345.class);
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        ExportParams exportParams = new ExportParams("12345工单报表", "导出人:" + (sysUser != null ? sysUser.getRealname() : ""), "12345工单");
        if (jeecgBaseConfig != null && jeecgBaseConfig.getPath() != null) {
            exportParams.setImageBasePath(jeecgBaseConfig.getPath().getUpload());
        }
        mv.addObject(NormalExcelConstants.PARAMS, exportParams);
        mv.addObject(NormalExcelConstants.DATA_LIST, exportList);
        return mv;
    }
}
