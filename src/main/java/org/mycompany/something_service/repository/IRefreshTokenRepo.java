package org.mycompany.something_service.repository;

import org.mycompany.something_service.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface IRefreshTokenRepo extends JpaRepository<RefreshToken,Long> {
    Optional<RefreshToken> findByRefreshToken(int hashedToken);

    @Modifying
    @Transactional
    @Query("""
    UPDATE RefreshToken rt
    SET rt.revoked = true, rt.revokeType = 'reuse detected'
    WHERE rt.userId = :userId
    """)
    void revokeAllByUserId(@Param("userId") long userId);
}
