package org.htzh.common.jetlinks.conf;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@Data
@ConfigurationProperties(prefix = "jetlinks")
public class JetLinksConfig {
    private ApiConfig iot;
    private ApiConfig view;
    private ApiConfig auto;

    @Data
    public static class ApiConfig {
        private String baseUrl;
//        private String tokenSupplier;
        private String clientId;
        private String secureKey;
    }
}
