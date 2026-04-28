package org.jeecg.modules.manage.workorder.controller;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.manage.workorder.entity.HotlineRegistration;
import org.jeecg.modules.manage.workorder.entity.Registration12345;
import org.jeecg.modules.manage.workorder.service.IHotlineRegistrationService;
import org.jeecg.modules.manage.workorder.service.IRegistration12345Service;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 工单统一接口：未回复列表、回复更新
 * 状态：1=热线，2=12345
 */
@Slf4j
@RestController
@RequestMapping("/workorder")
@RequiredArgsConstructor
public class WorkOrderUnifiedController {

    private final IHotlineRegistrationService hotlineRegistrationService;
    private final IRegistration12345Service registration12345Service;

    /**
     * 不分页查询所有未回复的热线和12345
     * 热线标识 type=1，12345标识 type=2
     */
    @GetMapping("/unrepliedList")
    public Result<List<Map<String, Object>>> unrepliedList() {
        List<Map<String, Object>> result = new ArrayList<>();

        // 热线：is_reply != '1' 为未回复，仅当前用户创建或工单接收人
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String username = loginUser != null ? loginUser.getUsername() : null;
        var hotlineQ = hotlineRegistrationService.lambdaQuery()
            .and(w -> w.ne(HotlineRegistration::getIsReply, "1").or().isNull(HotlineRegistration::getIsReply));
        if (oConvertUtils.isNotEmpty(username)) {
            hotlineQ.and(w -> w.eq(HotlineRegistration::getCreateBy, username)
                .or().eq(HotlineRegistration::getWorkOrderReceiver, username)
                .or().likeRight(HotlineRegistration::getWorkOrderReceiver, username + ",")
                .or().like(HotlineRegistration::getWorkOrderReceiver, "," + username + ",")
                .or().likeLeft(HotlineRegistration::getWorkOrderReceiver, "," + username));
        }
        List<HotlineRegistration> hotlineList = hotlineQ.orderByDesc(HotlineRegistration::getCreateTime).list();
        for (HotlineRegistration r : hotlineList) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", r.getId());
            m.put("type", 1);
            m.put("workOrderNo", r.getWorkOrderNo());
            m.put("callerNumber", r.getCallerNumber());
            m.put("customerName", r.getCustomerName()+"-"+r.getWorkOrderNo());
            m.put("customerAddress", r.getCustomerAddress());
            m.put("workOrderDesc", r.getWorkOrderDesc());
            m.put("createTime", r.getCreateTime());
            result.add(m);
        }

        // 12345：is_reply != '1' 为未回复，仅当前用户创建或工单接收人
        var r45Q = registration12345Service.lambdaQuery()
            .and(w -> w.ne(Registration12345::getIsReply, "1").or().isNull(Registration12345::getIsReply));
        if (oConvertUtils.isNotEmpty(username)) {
            r45Q.and(w -> w.eq(Registration12345::getCreateBy, username)
                .or().eq(Registration12345::getWorkOrderReceiver, username)
                .or().likeRight(Registration12345::getWorkOrderReceiver, username + ",")
                .or().like(Registration12345::getWorkOrderReceiver, "," + username + ",")
                .or().likeLeft(Registration12345::getWorkOrderReceiver, "," + username));
        }
        List<Registration12345> r12345List = r45Q.orderByDesc(Registration12345::getCreateTime).list();
        for (Registration12345 r : r12345List) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", r.getId());
            m.put("type", 2);
            m.put("workOrderNo", r.getWorkOrderNo());
            m.put("customerName", r.getContactName()+"-"+r.getWorkOrderNo());
            m.put("callerNumber", r.getContactPhone());
            m.put("workOrderDesc", r.getWorkOrderDesc());
            m.put("createTime", r.getCreateTime());
            result.add(m);
        }

        return Result.OK(result);
    }

    /**
     * 根据 id 和状态更新对应表的回复图片、录音
     * 参数：id, status(1=热线 2=12345), replyPhoto, replyRecording
     */
    @PutMapping("/reply")
    public Result<String> reply(@Valid @RequestBody ReplyDTO dto) {
        if (oConvertUtils.isEmpty(dto.getId())) {
            return Result.error("id 不能为空");
        }
        if (oConvertUtils.isEmpty(dto.getStatus())) {
            return Result.error("status 不能为空");
        }

        try {
            LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
            String updateBy = loginUser != null ? loginUser.getUsername() : null;

            if ("1".equals(dto.getStatus())) {
                HotlineRegistration entity = hotlineRegistrationService.getById(dto.getId());
                if (entity == null) {
                    return Result.error("未找到对应的热线登记记录");
                }
                entity.setReplyPhoto(dto.getReplyPhoto());
                entity.setReplyRecording(dto.getReplyRecording());
                entity.setIsReply("1");
                entity.setReplyTime(new Date());
                entity.setUpdateBy(updateBy);
                entity.setUpdateTime(new Date());
                hotlineRegistrationService.updateById(entity);
                return Result.OK("热线回复成功！");
            } else if ("2".equals(dto.getStatus())) {
                Registration12345 entity = registration12345Service.getById(dto.getId());
                if (entity == null) {
                    return Result.error("未找到对应的12345记录");
                }
                entity.setReplyPhoto(dto.getReplyPhoto());
                entity.setReplyRecording(dto.getReplyRecording());
                entity.setIsReply("1");
                entity.setReplyTime(new Date());
                entity.setUpdateBy(updateBy);
                entity.setUpdateTime(new Date());
                registration12345Service.updateById(entity);
                return Result.OK("12345回复成功！");
            } else {
                return Result.error("status 只能为 1(热线) 或 2(12345)");
            }
        } catch (Exception e) {
            log.error("回复失败", e);
            return Result.error("回复失败: " + e.getMessage());
        }
    }

    @Data
    public static class ReplyDTO {
        @NotBlank(message = "id不能为空")
        private String id;
        @NotBlank(message = "status不能为空")
        private String status; // 1=热线 2=12345
        private String replyPhoto;
        private String replyRecording;
    }
}
