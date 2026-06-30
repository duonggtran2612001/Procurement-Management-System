package org.mycompany.something_service.repository;

import org.mycompany.something_service.entity.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface IRoleRepo extends JpaRepository<Role,Long> {
    boolean existsByRole(String role);
    @Query("""
    SELECT r FROM Role r
    WHERE LOWER(r.role) = LOWER(:role)
    """)
    Optional<Role> findByRole(@Param("role") String role);
    @Query(
            """
            SELECT r FROM Role r
            WHERE (:role IS NULL OR r.role LIKE LOWER(CONCAT( '%',:role,'%')))
            """
    )
    Page<Role> getRoleList(@Param("role") String search, Pageable pageable);


 }
