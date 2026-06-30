package org.mycompany.something_service.service.Impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mycompany.something_service.config.GmailProperties;
import org.mycompany.something_service.config.MicrosoftGraphProperties;
import org.mycompany.something_service.enums.EmailProvider;
import org.mycompany.something_service.enums.EmailStatus;
import org.mycompany.something_service.service.IEmailService;
import org.mycompany.something_service.service.IVerificationTokenService;
import org.springframework.http.MediaType;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class MicrosoftMailService implements IEmailService {

    private final RestClient restClient ;
    private final MicrosoftTokenService  tokenService ;
    private final MicrosoftGraphProperties properties;

    private final IVerificationTokenService verificationTokenService;

    @Override
    public boolean supports(String senderKey) {
        return properties.getService().containsKey(senderKey);
    }

    @Override
    public void sendVerificationEmail(String senderKey,String email, String verifyLink, Long tokenId) {
        MicrosoftGraphProperties.ServiceConfig config = properties.getService().get(senderKey);

        String url = "https://graph.microsoft.com/v1.0/users/" + config.getSenderEmail() + "/sendMail";
        String token = tokenService.getAccessToken(senderKey);
        System.out.println(token);
        Map<String, Object> message = Map.of("message",
                Map.of("subject", "Account Verification",
                        "body", Map.of("contentType", "Text",
                                "content", verifyLink),
                        "toRecipients", List.of(
                                Map.of("emailAddress", Map.of(
                                        "address", email)
                                )
                        )
                )
        );
        try {
            restClient.post()
                    .uri(url)
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(message)
                    .retrieve()
                    .toBodilessEntity();
            verificationTokenService.updateTokenByEmailStatus(tokenId, EmailStatus.SENT);
        } catch (MailException e) {
            log.error("Email send failed to {}: {}", email, e.getMessage(), e);
//            log.error("Status: {}", e.getStatusCode());
//            log.error("Body: {}", e.getResponseBodyAsString());
            verificationTokenService.updateTokenByEmailStatus(tokenId,EmailStatus.FAILED);
        }
    }
}
