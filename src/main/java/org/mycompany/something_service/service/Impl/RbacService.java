package org.mycompany.something_service.service.Impl;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mycompany.something_service.dto.request.PermissionReq;
import org.mycompany.something_service.dto.request.RolePermissionReq;
import org.mycompany.something_service.dto.request.RoleReq;
import org.mycompany.something_service.dto.request.UserRoleReq;
import org.mycompany.something_service.dto.response.PermissionRes;
import org.mycompany.something_service.dto.response.RoleRes;
import org.mycompany.something_service.dto.response.UserRes;
import org.mycompany.something_service.entity.*;
import org.mycompany.something_service.enums.ErrorCode;
import org.mycompany.something_service.exception.AppException;
import org.mycompany.something_service.exception.DuplicatedException;
import org.mycompany.something_service.mapper.IPermissionMapper;
import org.mycompany.something_service.mapper.IRoleMapper;

import org.mycompany.something_service.mapper.IUserMapper;
import org.mycompany.something_service.repository.*;
import org.mycompany.something_service.service.IRbacService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RbacService implements IRbacService {
    private final IRoleRepo roleRepo;
    private final IPermissionRepo permissionRepo;
    private final IRolePermissionRepo rolePermissionRepo;
    private final IRoleMapper roleMapper;
    private final IPermissionMapper permissionMapper;
    private final IUserRoleRepo  userRoleRepo;
    private final IUserMapper  userMapper;

    private final IUserRepo userRepo;

    @Override
    public void createRole(RoleReq roleReq) {
        if(roleRepo.existsByRole(roleReq.role().toLowerCase())){
            throw new DuplicatedException(ErrorCode.DATA_DUPLICATED,List.of("Role"));
        }
        roleRepo.save(roleMapper.toEntity(roleReq));
    }

    @Override
    public void updateRole(Long id, RoleReq roleReq) {
        Role role = roleRepo.findById(id).orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND,"Role"));
        role.setRole(roleReq.role());
        role.setDescription(roleReq.description());
        roleRepo.save(role);
    }

    @Override
    public void deleteRole(Long id) {
        if(!roleRepo.existsById(id)){
            throw new AppException(ErrorCode.NOT_FOUND,"Role");
        }
        if(userRoleRepo.existsByRoleId(id)){
            throw new AppException(ErrorCode.ROLE_IN_USE,null);
        }
        roleRepo.deleteById(id);
    }

    @Override
    public Page<RoleRes> getRoleList(String search, Pageable pageable) {
        Page<Role> data = roleRepo.getRoleList(search,pageable);
        return data.map(roleMapper::toResponse);
    }

    @Override
    public void createPermission(PermissionReq permissionReq) {
        if (permissionRepo.existsByPermission(permissionReq.permission().toLowerCase())){
            throw new DuplicatedException(ErrorCode.DATA_DUPLICATED,List.of("Permission"));
        }
        permissionRepo.save(permissionMapper.toEntity(permissionReq));
    }

    @Override
    public void updatePermission(Long id, PermissionReq permissionReq) {
        Permission permission = permissionRepo.findById(id).orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND,"Permission"));
        permission.setPermission(permissionReq.permission());
        permission.setDescription(permissionReq.description());
        permissionRepo.save(permission);
    }

    @Override
    public void deletePermission(Long id) {
        if(!permissionRepo.existsById(id)){
            throw new AppException(ErrorCode.NOT_FOUND,"Permission");
        }
        if(rolePermissionRepo.existsByPermissionId(id)){
            throw new AppException(ErrorCode.PERMISSION_IN_USE,null);
        }
        permissionRepo.deleteById(id);

    }

    @Override
    public Page<PermissionRes> getPermissionList(String search, Pageable pageable){
        Page<Permission> data = permissionRepo.getPermissionList(search,pageable);
        return data.map(permissionMapper::toResponse);
    }

    @Override
    public void grantPermissiontoRole(RolePermissionReq rolePermissionReq) {
        Permission permission = permissionRepo.findById(rolePermissionReq.permissionId())
                .orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND,"Permission"));
        Role role = roleRepo.findById(rolePermissionReq.roleId())
                .orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND,"Role"));

        RolePermission rolePermission = new RolePermission();
        rolePermission.setPermission(permission);
        rolePermission.setRole(role);
        rolePermission.setCreatedBy(userRepo
                .getReferenceById(Long.valueOf(
                        SecurityContextHolder.getContext().getAuthentication().getName())));

        try{
            rolePermissionRepo.save(rolePermission);
        } catch (DataIntegrityViolationException e){
            throw new DuplicatedException(ErrorCode.DATA_DUPLICATED,List.of("RolePermission"));
        }

    }

    @Override
    public void revokePermissionFromRole(Long id) {
        if (!rolePermissionRepo.existsById(id)){
            throw new AppException(ErrorCode.NOT_FOUND,"RolePermission");
        }
        rolePermissionRepo.deleteById(id);
    }

    @Override
    public Page<PermissionRes> getPermissionsByRole(Long roleId, Pageable pageable) {
        Role role = roleRepo.findById(roleId).orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND, "Role"));
        Page<Permission> data = rolePermissionRepo.findAllByRole(pageable, role);
        return data.map(permission ->  permissionMapper.toResponse(permission));
    }

    @Override
    public Page<RoleRes> getRolesByPermission(Long permissionId, Pageable pageable) {
        Permission permission = permissionRepo.findById(permissionId)
                .orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND, "Permission"));
        Page<Role> data = rolePermissionRepo.findAllByPermission(pageable, permission);
        return data.map(role -> roleMapper.toResponse(role));
    }

    @Override
    @Transactional
    public void grantUserRole(UserRoleReq userRoleReq) {
        User user = userRepo.findById(userRoleReq.userId()).orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND, "User"));

        List<Role> roles = roleRepo.findAllById(userRoleReq.roleId());

        if (roles.size() != userRoleReq.roleId().size()) {
            Set<Long> foundIds = roles.stream()
                    .map(Role::getId)
                    .collect(Collectors.toSet());

            List<Long> missing = userRoleReq.roleId().stream()
                    .filter(id -> !foundIds.contains(id))
                    .toList();

            throw new AppException(
                    ErrorCode.NOT_FOUND,
                    missing.stream().map(String::valueOf).collect(Collectors.joining(", "))
            );
        }
        Set<Long> existingRoleIds = userRoleRepo.findRoleIdsByUser(user);
        User createBy = userRepo
                .getReferenceById(Long.valueOf(
                        SecurityContextHolder.getContext().getAuthentication().getName()));

        Set<UserRole> saveBatch = roles.stream()
                .filter(role -> !existingRoleIds.contains(role.getId()))
                .map(role -> {
                    UserRole userRole = new UserRole();
                    userRole.setRole(role);
                    userRole.setUser(user);
                    userRole.setCreatedBy(createBy);
                    return userRole;
                })
                .collect(Collectors.toSet());
        userRoleRepo.saveAll(saveBatch);


//        UserRole userRole = new UserRole();
//        userRole.setRole(roles);
//        userRole.setUser(user);
//        userRole.setCreatedBy(userRepo
//                .getReferenceById(Long.valueOf(
//                        SecurityContextHolder.getContext().getAuthentication().getName())));
//        try{
//            userRoleRepo.save(userRole);
//        } catch (DataIntegrityViolationException e){
//            throw new DuplicatedException(ErrorCode.DATA_DUPLICATED,List.of("UserRole"));
//        }

    }
    @Override
    public void revokeUserRole(Long id) {
        UserRole userRole = userRoleRepo.findById(id).orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND,"UserRole"));
        if(userRole.isRevoke()){
            return;
        }
        userRole.setRevoke(true);
        userRole.setUpdatedBy(userRepo
                .getReferenceById(Long.valueOf(
                        SecurityContextHolder.getContext().getAuthentication().getName())));

    }

    @Override
    public Page<UserRes> getUsersByRole(Long roleId, Pageable pageable) {
        Role role =  roleRepo.findById(roleId).orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND,"Role"));
        Page<User> data = userRoleRepo.findByRole(role,pageable);
        return data.map(user -> userMapper.toResponse(user));
    }

    public void InitRoleAdmin(User admin){
        Role adminRole = roleRepo.findByRole("Admin")
                .orElseGet(() -> roleRepo.save(
                        Role.builder()
                                .role("Admin")
                                .build()
                ));

        if (!userRoleRepo.existsByUserAndRole(admin, adminRole)) {

            UserRole userRole = UserRole.builder()
                    .user(admin)
                    .role(adminRole)
                    .createdBy(admin)
                    .build();

            userRoleRepo.save(userRole);
        }
    }

    public void InitRoleUser(User user){
        Role role = roleRepo.findByRole("user").orElseThrow(() ->  new AppException(ErrorCode.NOT_FOUND,"Role User"));
        UserRole userRole = new UserRole();
        userRole.setUser(user);
        userRole.setRole(role);
        userRole.setUpdatedBy(user);
        userRoleRepo.save(userRole);
    }
}
