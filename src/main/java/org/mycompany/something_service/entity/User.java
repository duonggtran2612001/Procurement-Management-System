package org.mycompany.something_service.entity;

import jakarta.persistence.*;
import lombok.*;
import org.jspecify.annotations.Nullable;
import org.mycompany.something_service.enums.OAuth2Provider;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Entity
@Table(name = "users")
@Getter @Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;
    //@GeneratedValue(strategy = GenerationType.UUID)
    private UUID userId;
    @Column(nullable = false)
    private String fullName;
    @Column(length = 11,nullable = false,unique = true)
    private String phone;

    private String userName;

    private String passWord;
    @Column(unique = true)
    private String email;
    private LocalDate dob;

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private List<UserRole> userRoles;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OAuth2Provider oAuth2Provider =  OAuth2Provider.LOCAL;

//    @Enumerated(EnumType.STRING)
//    @Column(nullable = false)
//    private Set<Role> role;
    @Column(nullable = false)
    private Boolean verified;


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    @Override
    public @Nullable String getPassword() {
        return this.passWord;
    }

    @Override
    public String getUsername() {
        return this.userName;
    }

    @Override
    public boolean isAccountNonExpired() {
        return UserDetails.super.isAccountNonExpired();
    }

    @Override
    public boolean isAccountNonLocked() {
        return UserDetails.super.isAccountNonLocked();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return UserDetails.super.isCredentialsNonExpired();
    }

    @Override
    public boolean isEnabled() {
        return this.verified;
    }

    public Set<String> getRoles() {
        return userRoles.stream()
                .filter(ur -> !ur.isRevoke())
                .map(userRole -> userRole.getRole().getRole())
                .collect(Collectors.toSet());
    }
}
