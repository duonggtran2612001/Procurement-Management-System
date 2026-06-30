package org.mycompany.something_service.mapper;

import org.mapstruct.Mapper;
import org.mycompany.something_service.dto.request.RoleReq;
import org.mycompany.something_service.dto.response.RoleRes;
import org.mycompany.something_service.entity.Role;

@Mapper(componentModel = "spring")
public interface IRoleMapper {
    Role toEntity(RoleReq roleReq);
    RoleRes toResponse(Role role);
}
