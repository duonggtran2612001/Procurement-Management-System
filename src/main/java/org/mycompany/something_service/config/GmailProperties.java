package org.mycompany.something_service.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Map;

@Setter @Getter
@ConfigurationProperties(prefix = "mail.gmail")
public class GmailProperties {

    private Map<String, SenderConfig> senders;
    @Getter @Setter
    public static class SenderConfig {

        private String host;
        private int port;
        private String username;
        private String password;

    }
}
