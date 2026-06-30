package org.mycompany.something_service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mycompany.something_service.dto.request.CategoryReq;
import org.mycompany.something_service.dto.response.CategoryRes;
import org.mycompany.something_service.entity.Category;

@Mapper(componentModel = "spring")
public interface ICategoryMapper {
    @Mapping(target = "id",ignore = true)
    @Mapping(target = "slug",ignore = true)
    @Mapping(target = "image_url",ignore = true)
    Category toEntity(CategoryReq req);
    CategoryRes toResponse(Category category);
}
