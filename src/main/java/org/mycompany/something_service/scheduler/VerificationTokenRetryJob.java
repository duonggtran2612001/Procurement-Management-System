package org.mycompany.something_service.scheduler;

import lombok.RequiredArgsConstructor;
import org.mycompany.something_service.entity.VerificationToken;
import org.mycompany.something_service.enums.EmailProvider;
import org.mycompany.something_service.enums.EmailStatus;
import org.mycompany.something_service.repository.IVerificationTokenRepo;
import org.mycompany.something_service.service.IEmailService;
import org.mycompany.something_service.service.Impl.GmailService;
import org.mycompany.something_service.service.Impl.VerificationTokenService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class VerificationTokenRetryJob {

    private final IVerificationTokenRepo repository;
    private final GmailService emailService;

    @Scheduled(fixedDelay = 300000) // 5 phút
    public void retryFailedEmails() {
        System.out.println("Reschedule job started");
        List<VerificationToken> failedTokens =
                repository.findRetryableToken(EmailStatus.FAILED);

        for (VerificationToken token : failedTokens) {

            if (token.isRevoked()) {
                continue;
            }

            if (token.getExpiryDate().isBefore(LocalDateTime.now())) {
                continue;
            }

            emailService.sendVerificationEmail("microsoft",
                    token.getUser().getEmail(),
                    token.getToken().toString(),
                    token.getId()
            );
        }
    }
}
