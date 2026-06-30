package org.mycompany.something_service.service.Factory;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.mycompany.something_service.config.GmailProperties;
import org.mycompany.something_service.enums.ErrorCode;
import org.mycompany.something_service.exception.AppException;
import org.mycompany.something_service.service.IEmailService;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Component;


import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

@Component
@RequiredArgsConstructor
public class EmailServiceFactory {
    private final List<IEmailService> emailServices;
    public IEmailService resolve(String senderKey) {
        return emailServices.stream()
                .filter(service -> service.supports(senderKey))
                .findFirst()
                .orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND,"Mail sender"));
    }

}
