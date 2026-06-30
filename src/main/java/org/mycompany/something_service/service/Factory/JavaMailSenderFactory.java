package org.mycompany.something_service.service.Factory;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.mycompany.something_service.config.GmailProperties;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

@Component
@RequiredArgsConstructor
public class JavaMailSenderFactory {
    private final GmailProperties properties;
    private final Map<String, JavaMailSender> cache = new HashMap<>();

    @PostConstruct
    public void init() {
        properties.getSenders().forEach((key, config) -> {
            JavaMailSenderImpl sender = new JavaMailSenderImpl();
            sender.setHost(config.getHost());
            sender.setPort(config.getPort());
            sender.setUsername(config.getUsername());
            sender.setPassword(config.getPassword());

            Properties props = sender.getJavaMailProperties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");

            cache.put(key, sender);
        });
    }

    public JavaMailSender get(String key) {
        return cache.get(key);
    }

    public String getFrom(String key) {
        return properties.getSenders().get(key).getUsername();
    }
}