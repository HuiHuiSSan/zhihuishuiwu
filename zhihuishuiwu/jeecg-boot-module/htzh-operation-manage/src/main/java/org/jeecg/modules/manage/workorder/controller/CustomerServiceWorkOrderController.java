package org.jeecg.modules.manage.workorder.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoDict;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.manage.workorder.entity.CustomerServiceWorkOrder;
import org.jeecg.modules.manage.workorder.service.ICustomerServiceWorkOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Date;

/**
 * @Description: 客服工单Controller
 * @Author: jeecg-boot
 * @Date: 2025-10-31
 * @Version: V1.0
 */
@Slf4j
@RestController
@RequestMapping("/workorder/customerServiceWorkOrder")
@Tag(name = "客服工单", description = "客服工单管理")
public class CustomerServiceWorkOrderController extends JeecgController<CustomerServiceWorkOrder, ICustomerServiceWorkOrderService> {

    @Autowired
    private ICustomerServiceWorkOrderService customerServiceWorkOrderService;

    /**
     * 分页列表查询
     */
    @AutoDict
    @GetMapping(value = "/list")
    @Operation(summary = "客服工单-分页列表查询")
    public Result<IPage<CustomerServiceWorkOrder>> queryPageList(
            CustomerServiceWorkOrder customerServiceWorkOrder,
            @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            HttpServletRequest req) {
        QueryWrapper<CustomerServiceWorkOrder> queryWrapper = 
            QueryGenerator.initQueryWrapper(customerServiceWorkOrder, req.getParameterMap());
        queryWrapper.orderByDesc("create_time");
        
        Page<CustomerServiceWorkOrder> page = new Page<>(pageNo, pageSize);
        IPage<CustomerServiceWorkOrder> pageList = customerServiceWorkOrderService.page(page, queryWrapper);
        
        return Result.OK(pageList);
    }

    /**
     * 添加
     */
    @PostMapping(value = "/add")
    @Operation(summary = "客服工单-添加")
    public Result<String> add(@RequestBody CustomerServiceWorkOrder customerServiceWorkOrder) {
        try {
            // 设置默认状态为待处理
            if (customerServiceWorkOrder.getStatus() == null) {
                customerServiceWorkOrder.setStatus("0");
            }
            customerServiceWorkOrderService.save(customerServiceWorkOrder);
            return Result.OK("添加成功！");
        } catch (Exception e) {
            log.error("添加客服工单失败", e);
            return Result.error("添加失败：" + e.getMessage());
        }
    }

    /**
     * 编辑
     */
    @AutoDict
    @PutMapping(value = "/edit")
    @Operation(summary = "客服工单-编辑")
    public Result<String> edit(@RequestBody CustomerServiceWorkOrder customerServiceWorkOrder) {
        try {
            customerServiceWorkOrderService.updateById(customerServiceWorkOrder);
            return Result.OK("编辑成功!");
        } catch (Exception e) {
            log.error("编辑客服工单失败", e);
            return Result.error("编辑失败：" + e.getMessage());
        }
    }

    /**
     * 通过id删除
     */
    @DeleteMapping(value = "/delete")
    @Operation(summary = "客服工单-通过id删除")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        try {
            customerServiceWorkOrderService.removeById(id);
            return Result.OK("删除成功!");
        } catch (Exception e) {
            log.error("删除客服工单失败", e);
            return Result.error("删除失败：" + e.getMessage());
        }
    }

    /**
     * 批量删除
     */
    @DeleteMapping(value = "/deleteBatch")
    @Operation(summary = "客服工单-批量删除")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        try {
            this.customerServiceWorkOrderService.removeByIds(Arrays.asList(ids.split(",")));
            return Result.OK("批量删除成功!");
        } catch (Exception e) {
            log.error("批量删除客服工单失败", e);
            return Result.error("批量删除失败：" + e.getMessage());
        }
    }

    /**
     * 通过id查询
     */
    @AutoDict
    @GetMapping(value = "/queryById")
    @Operation(summary = "客服工单-通过id查询")
    public Result<CustomerServiceWorkOrder> queryById(@RequestParam(name = "id", required = true) String id) {
        CustomerServiceWorkOrder customerServiceWorkOrder = customerServiceWorkOrderService.getById(id);
        if (customerServiceWorkOrder == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(customerServiceWorkOrder);
    }
}

