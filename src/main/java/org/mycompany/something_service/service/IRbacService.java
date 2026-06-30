package org.mycompany.something_service.service;


import org.mycompany.something_service.dto.request.PermissionReq;
import org.mycompany.something_service.dto.request.RolePermissionReq;
import org.mycompany.something_service.dto.request.RoleReq;
import org.mycompany.something_service.dto.request.UserRoleReq;
import org.mycompany.something_service.dto.response.PermissionRes;
import org.mycompany.something_service.dto.response.RoleRes;

import org.mycompany.something_service.dto.response.UserRes;
import org.mycompany.something_service.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IRbacService {
    void createRole(RoleReq roleReq);
    void updateRole(Long id, RoleReq roleReq);
    void deleteRole(Long id);
    Page<RoleRes> getRoleList(String search, Pageable pageable);

    void createPermission(PermissionReq permissionReq);
    void updatePermission(Long id, PermissionReq permissionReq);
    void deletePermission(Long id);
    Page<PermissionRes> getPermissionList(String search, Pageable pageable);

    void grantPermissiontoRole(RolePermissionReq rolePermissionReq);
    void revokePermissionFromRole(Long id);
    Page<PermissionRes> getPermissionsByRole(Long roleId, Pageable pageable);
    Page<RoleRes> getRolesByPermission(Long permissionId, Pageable pageable);

    void grantUserRole(UserRoleReq userRoleReq);
    void revokeUserRole(Long id);
    Page<UserRes> getUsersByRole(Long roleId, Pageable pageable);

    void InitRoleAdmin(User admin);
    void InitRoleUser(User user);
}
