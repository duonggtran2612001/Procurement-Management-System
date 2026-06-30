package org.mycompany.something_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.mycompany.something_service.enums.EmailStatus;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "verification_token")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class VerificationToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotNull
    @Column(unique = true)
    private UUID token;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    @NotNull
    private LocalDateTime expiryDate;
    @Column(nullable = false)
    private boolean revoked;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EmailStatus status = EmailStatus.PENDING;
    @Column(nullable = false)
    private LocalDateTime createdDate;
    private LocalDateTime verifiedDate;
    @Column(nullable = false)
    private int AutoRetryCount = 0;
    @Column(nullable = false)
    private int RetryCount = 0;
    @PrePersist
    public void prePersist()
    {
        this.createdDate = LocalDateTime.now();
    }

}
