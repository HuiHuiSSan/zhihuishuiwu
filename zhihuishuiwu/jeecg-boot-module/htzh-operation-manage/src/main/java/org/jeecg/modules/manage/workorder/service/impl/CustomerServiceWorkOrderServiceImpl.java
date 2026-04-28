package org.jeecg.modules.manage.workorder.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.manage.workorder.entity.CustomerServiceWorkOrder;
import org.jeecg.modules.manage.workorder.mapper.CustomerServiceWorkOrderMapper;
import org.jeecg.modules.manage.workorder.service.ICustomerServiceWorkOrderService;
import org.springframework.stereotype.Service;

/**
 * @Description: 客服工单ServiceImpl
 * @Author: jeecg-boot
 * @Date: 2025-10-31
 * @Version: V1.0
 */
@Slf4j
@Service
public class CustomerServiceWorkOrderServiceImpl extends ServiceImpl<CustomerServiceWorkOrderMapper, CustomerServiceWorkOrder> implements ICustomerServiceWorkOrderService {

}

