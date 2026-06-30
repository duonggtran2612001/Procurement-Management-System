package org.mycompany.something_service.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.mycompany.something_service.dto.request.*;
import org.mycompany.something_service.dto.response.ApiResponse;
import org.mycompany.something_service.service.Impl.RbacService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api/v1/rbac")
@RequiredArgsConstructor
public class RbacController extends BaseController{
    private final RbacService rbacService;

    @PostMapping("/assign_role_permission")
    public ResponseEntity<ApiResponse<String>>  assignRolePermission(@Valid @RequestBody RolePermissionReq rolePermissionReq){
        rbacService.grantPermissiontoRole(rolePermissionReq);
        return success(null);
    }

    @PostMapping("/role")
    public ResponseEntity<ApiResponse<String>>  createRole(@Valid @RequestBody RoleReq roleReq){
        rbacService.createRole(roleReq);
        return  success(null);
    }

    @DeleteMapping("/role/{id}")
    public ResponseEntity<ApiResponse<String>>  deleteRole(@PathVariable("id") String id){
        rbacService.deleteRole(Long.valueOf(id));
        return success(null);
    }

    @PatchMapping("/role/{id}")
    public ResponseEntity<ApiResponse<String>> updateRole(@PathVariable("id") String id, @Valid @RequestBody RoleReq roleReq){
        rbacService.updateRole(Long.valueOf(id), roleReq);
        return success(null);
    }

    @GetMapping("/role")
    public ResponseEntity<ApiResponse<String>>  getRoleList(
            @RequestParam(value = "search", required = false) String search,
            @PageableDefault(page = 0,size=50) Pageable pageable
    ){
        rbacService.getRoleList(search, pageable);
        return success(null);
    }

    @GetMapping("/role/{id}")
    public ResponseEntity<ApiResponse<String>>  getRoleByPermission(
            @PathVariable("id") String permissionId,
            @PageableDefault(page = 0,size=50) Pageable pageable
    ){
        rbacService.getRolesByPermission(Long.valueOf(permissionId), pageable);
        return success(null);
    }

    @PostMapping("/permission")
    public ResponseEntity<ApiResponse<String>>  createPermission(@Valid @RequestBody PermissionReq permissionReq){
        rbacService.createPermission(permissionReq);
        return success(null);
    }
    @DeleteMapping("/permission/{id}")
    public ResponseEntity<ApiResponse<String>>  deletePermission(@PathVariable("id") String permissionId){
        rbacService.deletePermission(Long.valueOf(permissionId));
        return success(null);
    }
    @PatchMapping("/permission/{id}")
    public ResponseEntity<ApiResponse<String>>  updatePermission(@PathVariable("id") String id, @Valid @RequestBody PermissionReq permissionReq){
        rbacService.updatePermission(Long.valueOf(id), permissionReq);
        return success(null);
    }
    @GetMapping("/permisison")
    public ResponseEntity<ApiResponse<String>>  getPermisisonList(
            @RequestParam(value = "search")  String search,
            @PageableDefault(page = 0,size=50) Pageable pageable
    ){
        rbacService.getPermissionList(search, pageable);
        return success(null);
    }
    @GetMapping("/permission/{id}")
    public ResponseEntity<ApiResponse<String>>  getPermisisonByRole(
            @PathVariable("id") String roleId,
            @PageableDefault(page = 0,size=50) Pageable pageable
    ){
        rbacService.getPermissionsByRole(Long.valueOf(roleId),pageable);
        return success(null);
    }

    @PostMapping("/role_permission")
    public ResponseEntity<ApiResponse<String>>  createRolePermission(@Valid @RequestBody RolePermissionReq rolePermissionReq){
        rbacService.grantPermissiontoRole(rolePermissionReq);
        return success(null);
    }
    @DeleteMapping("/role_permission/{id}")
    public ResponseEntity<ApiResponse<String>>  deleteRolePermission(@PathVariable("id") String id){
        rbacService.revokePermissionFromRole(Long.valueOf(id));
        return success(null);
    }

    @PostMapping("user_role")
    public ResponseEntity<ApiResponse<String>>  grantUserRole(@Valid @RequestBody UserRoleReq userRoleReq){
        rbacService.grantUserRole(userRoleReq);
        return success(null);
    }
    @DeleteMapping("user_role/{id}")
    public ResponseEntity<ApiResponse<String>>  revokeUserRole(@PathVariable("id") String id){
        rbacService.revokeUserRole(Long.valueOf(id));
        return success(null);
    }
    @GetMapping("user_role/{id}")
    public ResponseEntity<ApiResponse<String>>  getUserByRole(
            @PathVariable("id") String roleId,
            @PageableDefault(page = 0,size=50) Pageable pageable
    ){
        rbacService.getUsersByRole(Long.valueOf(roleId),pageable);
        return success(null);
    }
}
