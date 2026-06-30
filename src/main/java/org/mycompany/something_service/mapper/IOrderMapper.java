package org.mycompany.something_service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mycompany.something_service.dto.response.OrderRes;
import org.mycompany.something_service.entity.Order;

@Mapper(componentModel = "spring")
public interface IOrderMapper {
    @Mapping(source = "status.status", target = "status")
    OrderRes toOrderRes(Order order);
}
