package org.mycompany.something_service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mycompany.something_service.dto.request.PermissionReq;
import org.mycompany.something_service.dto.response.PermissionRes;
import org.mycompany.something_service.entity.Permission;

@Mapper(componentModel = "spring")
public interface IPermissionMapper {
    @Mapping(target = "id",ignore = true)
    Permission toEntity(PermissionReq permissionReq);

    PermissionRes toResponse(Permission permission);
}
