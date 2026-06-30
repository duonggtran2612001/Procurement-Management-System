package org.mycompany.something_service.repository;

import org.mycompany.something_service.dto.response.PermissionRes;
import org.mycompany.something_service.entity.Permission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface IPermissionRepo extends JpaRepository<Permission,Long> {
    boolean existsByPermission(String permission);

    @Query(
            """
            SELECT p FROM Permission p
            WHERE (:permission IS NULL OR p.permission LIKE LOWER(CONCAT('%',:permission,'%')))
            """
    )
    Page<Permission> getPermissionList(@Param("permission") String search, Pageable pageable);
}
