package org.jeecg.modules.manage.workorder.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.modules.manage.workorder.entity.HotlineRegistration;
import org.jeecg.modules.manage.workorder.mapper.HotlineRegistrationMapper;
import org.jeecg.modules.manage.workorder.service.IHotlineRegistrationService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
public class HotlineRegistrationServiceImpl
        extends ServiceImpl<HotlineRegistrationMapper, HotlineRegistration>
        implements IHotlineRegistrationService {

    private static final String PREFIX = "RX";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Override
    public synchronized String generateWorkOrderNo() {
        String datePart = LocalDate.now().format(DATE_FORMAT);
        String prefix = PREFIX + datePart;
        LambdaQueryWrapper<HotlineRegistration> qw = new LambdaQueryWrapper<>();
        qw.likeRight(HotlineRegistration::getWorkOrderNo, prefix)
          .orderByDesc(HotlineRegistration::getWorkOrderNo)
          .last("LIMIT 1");
        HotlineRegistration last = getOne(qw);
        int nextSeq = 1;
        if (last != null && last.getWorkOrderNo() != null && last.getWorkOrderNo().length() >= prefix.length() + 4) {
            try {
                String seqPart = last.getWorkOrderNo().substring(prefix.length());
                nextSeq = Integer.parseInt(seqPart) + 1;
            } catch (NumberFormatException ignored) {
            }
        }
        return prefix + String.format("%04d", nextSeq);
    }
}

