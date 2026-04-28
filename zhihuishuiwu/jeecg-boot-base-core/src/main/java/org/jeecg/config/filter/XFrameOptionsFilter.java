package org.jeecg.config.filter;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.servlet.*;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * X-Frame-Options 响应头过滤器
 * 用于控制页面是否可以被嵌入到 iframe 中
 *
 * 配置说明：
 * 1. ALLOW_ALL: 允许任何域名嵌入（移除 X-Frame-Options，存在安全风险，不推荐）
 * 2. SAMEORIGIN: 只允许同源页面嵌入（默认，安全）
 * 3. 使用 Content-Security-Policy: frame-ancestors 指定允许的域名（推荐方式）
 *
 * @author system
 */
@Component
@Order(1)
public class XFrameOptionsFilter implements Filter {

    /**
     * 配置模式：
     * - ALLOW_ALL: 完全允许任何域名嵌入（移除 X-Frame-Options）
     * - SAMEORIGIN: 只允许同源嵌入（默认）
     * - SPECIFIC_DOMAINS: 允许指定域名嵌入（需要配置 CSP）
     */
    private enum FrameOptionsMode {
        ALLOW_ALL,      // 允许任何域名嵌入
        SAMEORIGIN,     // 只允许同源嵌入
        SPECIFIC_DOMAINS // 允许指定域名嵌入（使用 CSP）
    }

    /**
     * 当前配置模式：根据需要修改
     * - 如果需要允许任何域名嵌入，设置为 ALLOW_ALL
     * - 如果只允许同源，保持 SAMEORIGIN（默认，更安全）
     * - 如果允许指定域名，设置为 SPECIFIC_DOMAINS 并配置 allowedDomains
     */
    private static final FrameOptionsMode MODE = FrameOptionsMode.ALLOW_ALL;

    /**
     * 允许嵌入的域名列表（当 MODE = SPECIFIC_DOMAINS 时使用）
     * 例如：http://124.128.219.6, https://example.com, http://192.168.1.100
     */
    private static final String[] ALLOWED_DOMAINS = {
            "http://124.128.219.6",
            "https://example.com"
            // 添加更多允许的域名
    };

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        switch (MODE) {
            case ALLOW_ALL:
                // 完全允许：移除 X-Frame-Options 响应头
                // 注意：这样配置存在点击劫持风险，请谨慎使用
                // 什么都不设置，让后端原有的响应头被覆盖或移除
                break;

            case SAMEORIGIN:
                // 只允许同源嵌入
                httpResponse.setHeader("X-Frame-Options", "SAMEORIGIN");
                break;

            case SPECIFIC_DOMAINS:
                // 使用 Content-Security-Policy（更现代、更灵活）
                // X-Frame-Options 已被 CSP 的 frame-ancestors 替代
                StringBuilder csp = new StringBuilder("frame-ancestors ");
                for (int i = 0; i < ALLOWED_DOMAINS.length; i++) {
                    if (i > 0) {
                        csp.append(" ");
                    }
                    csp.append(ALLOWED_DOMAINS[i]);
                }
                httpResponse.setHeader("Content-Security-Policy", csp.toString());
                // 移除 X-Frame-Options（CSP 优先级更高）
                break;

            default:
                httpResponse.setHeader("X-Frame-Options", "SAMEORIGIN");
        }

        // 继续执行过滤器链
        chain.doFilter(request, response);
    }
}

