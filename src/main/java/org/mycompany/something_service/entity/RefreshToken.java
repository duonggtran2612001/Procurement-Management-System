package org.mycompany.something_service.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

@Entity
@Table(name = "token")
@Builder @Getter @Setter
@AllArgsConstructor
@NoArgsConstructor

public class RefreshToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "refresh_token", nullable = false)
    private int refreshToken;
    @Column(name = "expire_date", nullable = false)
    private LocalDateTime expireDate;
    @Column(name = "device_info", nullable = false)
    private String deviceInfo;
    @Column(nullable = false)
    private boolean revoked;
    @Column(name = "user_id",nullable = false)
    private Long userId;
    @Column(name = "create_at",nullable = false)
    private LocalDateTime createdDate;
    @Column(name = "revoke_type")
    private String revokeType;
}
