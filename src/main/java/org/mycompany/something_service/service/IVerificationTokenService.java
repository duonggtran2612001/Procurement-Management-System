package org.mycompany.something_service.service;


import org.mycompany.something_service.entity.VerificationToken;
import org.mycompany.something_service.enums.EmailStatus;

import java.util.UUID;

public interface IVerificationTokenService {
    VerificationToken createToken(Long userId);
    void updateTokenByEmailStatus(Long id, EmailStatus status);
    void verifyToken(UUID vt);
    void resendVerification(String email);
}
