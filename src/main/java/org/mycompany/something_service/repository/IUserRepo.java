package org.mycompany.something_service.repository;

import org.mycompany.something_service.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;


import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository

//@Component
public interface IUserRepo extends JpaRepository<User,Long> {
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);


    Page<User> findAll(Specification<User> userSpecification, Pageable pageable);
    Optional<User> findByEmail(String email);
    Optional<User> findByUserId(UUID id);
    @Query("""
    select distinct u
    from User u
    left join fetch u.userRoles ur
    left join fetch ur.role
    where u.id in :ids
    
    """)
    List<User> findAllWithRoles(@Param("ids") List<Long> ids);

    Optional<User> findByEmailAndVerifiedTrue(String email);
}
