package org.mycompany.something_service.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
@ConfigurationProperties(prefix = "microsoft")
@Getter
@Setter
public class MicrosoftGraphProperties {
    private Map<String, ServiceConfig> service;

    @Getter @Setter
    public static class ServiceConfig {
        private String tenantId;
        private String clientId;
        private String clientSecret;
        private String senderEmail;
    }
}
