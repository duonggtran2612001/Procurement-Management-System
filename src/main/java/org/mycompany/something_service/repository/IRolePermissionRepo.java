package org.mycompany.something_service.repository;

import org.mycompany.something_service.entity.Permission;
import org.mycompany.something_service.entity.Role;
import org.mycompany.something_service.entity.RolePermission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IRolePermissionRepo extends JpaRepository<RolePermission, Long> {
    boolean existsByPermissionId(Long permissionId);
    Page<Permission> findAllByRole(Pageable pageable, Role role);
    Page<Role> findAllByPermission(Pageable pageable, Permission permission);
}
