package org.jeecg.modules.manage.workorder.service;

import com.baidu.aip.ocr.AipOcr;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.config.JeecgBaseConfig;
import org.jeecg.config.vo.BaiduApi;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * 百度 OCR 服务，每月限制 500 次调用
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BaiduOcrService {

    private static final int MONTHLY_LIMIT = 500;
    private static final DateTimeFormatter YEAR_MONTH = DateTimeFormatter.ofPattern("yyyy-MM");

    private final JeecgBaseConfig jeecgBaseConfig;
    private final JdbcTemplate jdbcTemplate;

    private AipOcr aipOcr;

    @PostConstruct
    public void init() {
        BaiduApi api = jeecgBaseConfig != null ? jeecgBaseConfig.getBaiduApi() : null;
        if (api == null || oConvertUtils.isEmpty(api.getAppId()) || oConvertUtils.isEmpty(api.getApiKey())
                || oConvertUtils.isEmpty(api.getSecretKey())) {
            log.warn("百度 API 未配置，OCR 功能不可用");
            return;
        }
        try {
            aipOcr = new AipOcr(api.getAppId(), api.getApiKey(), api.getSecretKey());
            aipOcr.setConnectionTimeoutInMillis(5000);
            aipOcr.setSocketTimeoutInMillis(10000);
            log.info("百度 OCR 客户端初始化成功");
        } catch (Exception e) {
            log.error("百度 OCR 初始化失败", e);
        }
    }

    /**
     * 识别图片中的文字，返回合并后的文本。每月最多 500 次。
     */
    public String recognize(byte[] imageBytes) {
        if (aipOcr == null) {
            throw new IllegalStateException("OCR 服务未配置，请在 application.yml 中配置 baidu-api");
        }
        String yearMonth = java.time.YearMonth.now().format(YEAR_MONTH);
        int current = getCurrentCount(yearMonth);
        if (current >= MONTHLY_LIMIT) {
            throw new IllegalStateException("本月 OCR 调用已达上限 " + MONTHLY_LIMIT + " 次，请下月再试");
        }
        try {
            JSONObject result = aipOcr.basicGeneral(imageBytes, new HashMap<>());
            if (result.has("error_code") && result.getInt("error_code") != 0) {
                String errMsg = result.optString("error_msg", "OCR 识别失败");
                throw new RuntimeException("百度 OCR 返回错误: " + errMsg);
            }
            StringBuilder sb = new StringBuilder();
            JSONArray wordsResult = result.optJSONArray("words_result");
            if (wordsResult != null) {
                for (int i = 0; i < wordsResult.length(); i++) {
                    JSONObject item = wordsResult.getJSONObject(i);
                    if (item.has("words")) {
                        sb.append(item.getString("words")).append("\n");
                    }
                }
            }
            incrementCount(yearMonth);
            return sb.toString().trim();
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("OCR 识别异常", e);
            throw new RuntimeException("OCR 识别失败: " + e.getMessage());
        }
    }

    private int getCurrentCount(String yearMonth) {
        try {
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT call_count FROM ocr_monthly_usage WHERE year_month = ?",
                    Integer.class, yearMonth);
            return count != null ? count : 0;
        } catch (Exception e) {
            log.warn("查询 OCR 调用次数失败，将视为 0: {}", e.getMessage());
            return 0;
        }
    }

    private void incrementCount(String yearMonth) {
        try {
            int updated = jdbcTemplate.update(
                    "UPDATE ocr_monthly_usage SET call_count = call_count + 1 WHERE year_month = ?", yearMonth);
            if (updated == 0) {
                try {
                    jdbcTemplate.update("INSERT INTO ocr_monthly_usage (year_month, call_count) VALUES (?, 1)", yearMonth);
                } catch (Exception insertEx) {
                    jdbcTemplate.update(
                            "UPDATE ocr_monthly_usage SET call_count = call_count + 1 WHERE year_month = ?", yearMonth);
                }
            }
        } catch (Exception e) {
            log.warn("更新 OCR 调用次数失败: {}", e.getMessage());
        }
    }

    /**
     * 获取本月剩余可用次数
     */
    public Map<String, Object> getUsageInfo() {
        String yearMonth = java.time.YearMonth.now().format(YEAR_MONTH);
        int used = getCurrentCount(yearMonth);
        return Map.of(
                "yearMonth", yearMonth,
                "used", used,
                "limit", MONTHLY_LIMIT,
                "remaining", Math.max(0, MONTHLY_LIMIT - used)
        );
    }
}
