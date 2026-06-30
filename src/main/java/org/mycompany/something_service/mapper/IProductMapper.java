package org.mycompany.something_service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mycompany.something_service.dto.request.ProductReq;
import org.mycompany.something_service.dto.response.ProductRes;
import org.mycompany.something_service.entity.Product;

@Mapper(componentModel = "spring")
public interface IProductMapper {
    @Mapping(target = "id",ignore = true)
    @Mapping(source = "category.name", target = "category")
    ProductRes  toProductRes(Product product);
    @Mapping(target = "category",ignore = true)
    @Mapping(target = "id",ignore = true)
    Product toEntity(ProductReq productReq);
}
