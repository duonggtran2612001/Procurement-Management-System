package org.mycompany.something_service.repository;

import org.mycompany.something_service.entity.VerificationToken;
import org.mycompany.something_service.enums.EmailStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface IVerificationTokenRepo extends JpaRepository<VerificationToken, Long> {
    @Query("""
    SELECT t
    FROM VerificationToken t
    WHERE t.verifiedDate IS NULL
      AND t.revoked = false
      AND t.status = :status
      AND t.expiryDate > CURRENT_TIMESTAMP
""")
    List<VerificationToken> findRetryableToken(@Param("status") EmailStatus status);
    @Query(
            """
            SELECT t
            FROM VerificationToken t
            WHERE t.token = :token
            AND t.revoked = false
            AND expiryDate > CURRENT_TIMESTAMP
            """
    )
    Optional<VerificationToken> findValidToken(@Param("token") UUID token);

    @Modifying
    @Query("UPDATE VerificationToken vt SET vt.revoked = true WHERE vt.user.email = :email AND vt.revoked = false")
    int revokeAllActiveTokensByEmail(@Param("email") String email);
}
