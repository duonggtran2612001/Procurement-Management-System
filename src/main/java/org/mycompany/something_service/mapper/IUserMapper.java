package org.mycompany.something_service.mapper;

import org.mapstruct.Mapper;

import org.mapstruct.Mapping;
import org.mycompany.something_service.dto.request.RegisterReq;
import org.mycompany.something_service.dto.request.UserReq;
import org.mycompany.something_service.dto.response.UserRes;
import org.mycompany.something_service.entity.User;

@Mapper (componentModel = "spring")
public interface IUserMapper {
    @Mapping(target = "id",ignore = true)
    @Mapping(target = "verified",ignore = true)
    @Mapping(target = "userId",ignore = true)
    @Mapping(target = "passWord",ignore = true)
    @Mapping(target = "oAuth2Provider",ignore = true)
    User toEntity(UserReq userReq);

    UserRes toResponse(User user);

    @Mapping(target = "id",ignore = true)
    @Mapping(target = "verified",ignore = true)
    @Mapping(target = "userId",ignore = true)
    @Mapping(target = "passWord",ignore = true)
    @Mapping(target = "oAuth2Provider",ignore = true)
    User RegisterReqToEntity(RegisterReq req);

    //User LoginRe

}
