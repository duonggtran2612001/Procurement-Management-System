package org.mycompany.something_service.service;

import jakarta.validation.constraints.Email;
import org.mycompany.something_service.entity.User;
import org.mycompany.something_service.enums.EmailProvider;

public interface IEmailService {
    boolean supports(String senderKey);
    void sendVerificationEmail(String senderKey,String email,String token,Long tokenId);
}
