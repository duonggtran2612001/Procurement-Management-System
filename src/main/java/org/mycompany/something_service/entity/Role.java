package org.mycompany.something_service.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "role")
@Builder
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String role;
    private String description;



}
