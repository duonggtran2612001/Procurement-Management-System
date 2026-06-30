package org.mycompany.something_service.entity;

import jakarta.persistence.*;
import lombok.*;

import java.awt.*;
import java.math.BigDecimal;

@Entity
@Getter@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "product")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "name",nullable = false)
    private String name;

    @Column
    private String description;

    @Column(nullable = false)
    private BigDecimal price;

    private String img_url;

    //@ManyToOne(fetch = FetchType.LAZY)
    //@JoinColumn(name = "status_id", nullable = false)
    private String status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

}
