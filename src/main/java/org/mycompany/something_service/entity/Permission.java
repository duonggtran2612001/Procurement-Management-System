package org.mycompany.something_service.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "permission")
@NoArgsConstructor
@AllArgsConstructor
@Builder @Setter @Getter
public class Permission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String permission;
    private String description;
}
