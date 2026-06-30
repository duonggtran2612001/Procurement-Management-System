package org.mycompany.something_service.service.Impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.mycompany.something_service.dto.Event.RegisteredEvent;
import org.mycompany.something_service.entity.User;
import org.mycompany.something_service.entity.VerificationToken;
import org.mycompany.something_service.enums.EmailStatus;
import org.mycompany.something_service.enums.ErrorCode;
import org.mycompany.something_service.exception.AppException;
import org.mycompany.something_service.repository.IUserRepo;
import org.mycompany.something_service.repository.IVerificationTokenRepo;
import org.mycompany.something_service.service.IVerificationTokenService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VerificationTokenService implements IVerificationTokenService {
    private final IVerificationTokenRepo verificationTokenRepo;
    private final IUserRepo userRepo;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public VerificationToken createToken(Long userId) {
        User user = userRepo.findById(userId).orElseThrow(()->new AppException(ErrorCode.NOT_FOUND,"User"));
        String token = UUID.randomUUID().toString();
        VerificationToken vt = new VerificationToken();
        vt.setToken(UUID.fromString(token));
        vt.setUser(user);
        vt.setExpiryDate(LocalDateTime.now().plusMinutes(15));
        return verificationTokenRepo.save(vt);

    }

    @Override
    public void resendVerification(String email){
        int revokedCount =  verificationTokenRepo.revokeAllActiveTokensByEmail(email);
        if (revokedCount > 0){
            User user = userRepo.findByEmail(email).get();
            eventPublisher.publishEvent(new RegisteredEvent(user.getId(),user.getEmail()));
        }
    }

    @Transactional
    public void verifyToken(UUID vt){
        VerificationToken token = verificationTokenRepo.findValidToken(vt).orElseThrow(()->new AppException(ErrorCode.INVALID_TOKEN,""));
        token.setVerifiedDate(LocalDateTime.now());
        token.setRevoked(true);
        User user = userRepo.findById(token.getUser().getId()).orElseThrow(()->new AppException(ErrorCode.NOT_FOUND,"User"));
        user.setVerified(true);
    }

    @Override
    public void updateTokenByEmailStatus(Long id, EmailStatus status) {
        VerificationToken token = verificationTokenRepo.findById(id).orElseThrow(()->new AppException(ErrorCode.NOT_FOUND,"VerificationToken"));
        token.setStatus(status);
    }


}
