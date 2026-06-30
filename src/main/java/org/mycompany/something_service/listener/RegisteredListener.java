package org.mycompany.something_service.listener;

import lombok.RequiredArgsConstructor;
import org.mycompany.something_service.dto.Event.RegisteredEvent;
import org.mycompany.something_service.entity.VerificationToken;
import org.mycompany.something_service.enums.EmailProvider;
import org.mycompany.something_service.service.Factory.EmailServiceFactory;
import org.mycompany.something_service.service.IEmailService;
import org.mycompany.something_service.service.IVerificationTokenService;
import org.mycompany.something_service.service.Impl.GmailService;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RegisteredListener {

    private final IVerificationTokenService verificationTokenService;
    private final EmailServiceFactory emailServiceFactory;

    @Async
    @EventListener
    public void handle(RegisteredEvent event) {

        VerificationToken token = verificationTokenService.createToken(event.userId());

        String verifyLink = "http://localhost:8080/api/v1/auth/verify?token=" + token.getToken();

        emailServiceFactory.resolve("alert")
                .sendVerificationEmail("alert",
                event.email(),
                verifyLink,
                token.getId()

        );
    }
}
