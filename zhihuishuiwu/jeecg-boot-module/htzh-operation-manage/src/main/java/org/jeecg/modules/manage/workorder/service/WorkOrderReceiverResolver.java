package org.jeecg.modules.manage.workorder.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.constant.ProvinceCityArea;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.manage.workorder.entity.ServiceAreaRegion;
import org.jeecg.modules.manage.workorder.entity.ServiceAreaUserVo;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 根据工单描述/问题描述中的 XX镇、XX街道、XX区、XX县 等关键字，
 * 匹配片区行政区划，自动确定工单接收人（片区负责人）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkOrderReceiverResolver {

    private static final Pattern REGION_KEYWORD_PATTERN = Pattern.compile("([\\u4e00-\\u9fa5]+(?:镇|街道|区|县))");

    private final ProvinceCityArea provinceCityArea;
    private final IServiceAreaRegionService serviceAreaRegionService;
    private final IServiceAreaUserService serviceAreaUserService;

    /**
     * 根据描述文本解析工单接收人（用户名，多个逗号分隔）
     * @param description 工单描述或问题描述
     * @return 接收人用户名，多人时逗号分隔；未匹配到则返回 null
     */
    public String resolveReceiver(String description) {
        if (oConvertUtils.isEmpty(description)) {
            return null;
        }
        Set<String> keywords = extractRegionKeywords(description);
        if (keywords.isEmpty()) {
            return null;
        }
        List<ServiceAreaRegion> regions = serviceAreaRegionService.list();
        for (ServiceAreaRegion r : regions) {
            Set<String> regionNames = collectRegionNames(r);
            for (String kw : keywords) {
                if (oConvertUtils.isEmpty(kw)) continue;
                final String k = kw;
                if (regionNames.stream().anyMatch(name -> name != null && (name.equals(k) || k.contains(name) || name.contains(k)))) {
                    String receivers = getAllReceiversByAreaId(r.getAreaId());
                    if (oConvertUtils.isNotEmpty(receivers)) {
                        return receivers;
                    }
                }
            }
        }
        return null;
    }

    private Set<String> extractRegionKeywords(String description) {
        Set<String> result = new HashSet<>();
        Matcher m = REGION_KEYWORD_PATTERN.matcher(description);
        while (m.find()) {
            String g = m.group(1);
            if (oConvertUtils.isNotEmpty(g)) {
                result.add(g);
            }
        }
        return result;
    }

    private Set<String> collectRegionNames(ServiceAreaRegion r) {
        Set<String> names = new HashSet<>();
        if (oConvertUtils.isNotEmpty(r.getRegionCode())) {
            String[] codes = r.getRegionCode().split(",");
            String lastCode = codes[codes.length - 1].trim();
            if (oConvertUtils.isNotEmpty(lastCode)) {
                String fullText = provinceCityArea.getText(lastCode);
                if (oConvertUtils.isNotEmpty(fullText)) {
                    String leafName = fullText.contains("/") ? fullText.substring(fullText.lastIndexOf("/") + 1) : fullText;
                    names.add(leafName);
                }
            }
        }
        if (oConvertUtils.isNotEmpty(r.getRegionNames())) {
            Arrays.stream(r.getRegionNames().split("[,，;；]"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .forEach(names::add);
        }
        return names;
    }

    /** 获取片区所有负责人的用户名，逗号分隔 */
    private String getAllReceiversByAreaId(String areaId) {
        List<ServiceAreaUserVo> users = serviceAreaUserService.listUserByAreaId(areaId);
        if (users == null || users.isEmpty()) {
            return null;
        }
        String joined = users.stream()
            .map(ServiceAreaUserVo::getUsername)
            .filter(oConvertUtils::isNotEmpty)
            .collect(Collectors.joining(","));
        return oConvertUtils.isEmpty(joined) ? null : joined;
    }
}
