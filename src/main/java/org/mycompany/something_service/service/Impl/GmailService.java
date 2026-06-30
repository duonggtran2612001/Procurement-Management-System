package org.mycompany.something_service.service.Impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mycompany.something_service.config.GmailProperties;
import org.mycompany.something_service.enums.EmailStatus;
import org.mycompany.something_service.service.Factory.JavaMailSenderFactory;
import org.mycompany.something_service.service.IEmailService;
import org.mycompany.something_service.service.IVerificationTokenService;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class GmailService implements IEmailService {

    private final GmailProperties gmailProperties;
    private final JavaMailSenderFactory mailSenderFactory;
    private final IVerificationTokenService verificationTokenService;

    @Override
    public boolean supports(String senderKey) {
        return gmailProperties.getSenders().containsKey(senderKey);
    }
    @Override
    public void sendVerificationEmail(String senderKey,String email,String verifyLink,Long tokenId) {
        JavaMailSender sender = mailSenderFactory.get(senderKey);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mailSenderFactory.getFrom(senderKey));
        message.setTo(email);
        message.setSubject("Account Verification");
        message.setText(verifyLink);
        try {
            sender.send(message);
            verificationTokenService.updateTokenByEmailStatus(tokenId, EmailStatus.SENT);
        } catch (MailException e) {
            log.error("Email send failed to {}: {}", email, e.getMessage(), e);
            verificationTokenService.updateTokenByEmailStatus(tokenId,EmailStatus.FAILED);
        }
    }
}